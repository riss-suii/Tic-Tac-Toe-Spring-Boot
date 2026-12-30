package com.svi.repository.impl;

import com.svi.config.AppProperties;
import com.svi.enums.ErrorMessage;
import com.svi.exception.StorageException;
import com.svi.enums.Symbol;
import com.svi.model.Room;
import com.svi.repository.RoomRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Repository;

@Repository
public class FlatFileRoomRepository implements RoomRepository {
    private static final String PREFIX = "room-";
    private static final String SUFFIX = ".txt";
    private static final int FIRST_CELL = 3;
    private static final int FIELD_COUNT = 12;

    private final FileLocks locks = new FileLocks();
    private final Path folder;

    public FlatFileRoomRepository(AppProperties properties) {
        this.folder = properties.recordsPath();
    }

    @Override
    public Optional<Room> findByKey(String key) {
        Path file = fileFor(key);
        synchronized (locks.forFile(file)) {
            return Files.isRegularFile(file) ? Optional.of(read(file)) : Optional.empty();
        }
    }

    @Override
    public List<Room> findAll() {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().startsWith(PREFIX))
                    .sorted()
                    .map(file -> {
                        synchronized (locks.forFile(file)) {
                            return read(file);
                        }
                    })
                    .toList();
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_READ, e);
        }
    }

    @Override
    public void save(Room room) {
        List<String> fields = new ArrayList<>();
        fields.add(room.key());
        fields.add(Boolean.toString(room.started()));
        fields.add(room.lastTile() == null ? "" : room.lastTile().name());
        room.cells().forEach(cell -> fields.add(cell == null ? "" : cell.name()));
        String line = String.join(",", fields);
        Path file = fileFor(room.key());
        synchronized (locks.forFile(file)) {
            try {
                Files.createDirectories(folder);
                Files.writeString(file, line);
            } catch (IOException e) {
                throw new StorageException(ErrorMessage.UNABLE_TO_SAVE, e);
            }
        }
    }

    @Override
    public boolean delete(String key) {
        Path file = fileFor(key);
        synchronized (locks.forFile(file)) {
            try {
                return Files.deleteIfExists(file);
            } catch (IOException e) {
                throw new StorageException(ErrorMessage.UNABLE_TO_DELETE, e);
            }
        }
    }

    private Path fileFor(String key) {
        return folder.resolve(PREFIX + key + SUFFIX);
    }

    private Room read(Path file) {
        try {
            String[] fields = Files.readString(file).trim().split(",", -1);
            if (fields.length != FIELD_COUNT) {
                throw new StorageException(ErrorMessage.UNABLE_TO_READ,
                        new IOException("Malformed room record in " + file.getFileName()));
            }
            List<Symbol> cells = new ArrayList<>();
            for (int i = FIRST_CELL; i < fields.length; i++) {
                cells.add(parseSymbol(fields[i]));
            }
            return new Room(fields[0], Boolean.parseBoolean(fields[1]), parseSymbol(fields[2]), cells);
        } catch (IOException | IllegalArgumentException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_READ, e);
        }
    }

    private static Symbol parseSymbol(String field) {
        return field.isEmpty() ? null : Symbol.valueOf(field);
    }
}
