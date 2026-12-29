package com.svi.repository.impl;

import com.svi.config.AppProperties;
import com.svi.constant.ErrorMessage;
import com.svi.exception.StorageException;
import com.svi.model.Room;
import com.svi.repository.RoomRepository;
import com.svi.validation.Patterns;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.springframework.stereotype.Repository;

@Repository
public class FlatFileRoomRepository implements RoomRepository {
    private static final String PREFIX = "room-";
    private static final String SUFFIX = ".txt";
    private static final int FIRST_CELL = 3;
    private static final int FIELD_COUNT = 12;

    private final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<>();
    private final Path folder;

    public FlatFileRoomRepository(AppProperties properties) {
        this.folder = properties.recordsPath().resolve("rooms");
    }

    @Override
    public Optional<Room> findByKey(String key) {
        Path file = fileFor(key);
        synchronized (lockFor(file)) {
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
                        synchronized (lockFor(file)) {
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
        String line = String.join(",", room.key(), Boolean.toString(room.started()), room.lastTile(),
                String.join(",", room.cells()));
        Path file = fileFor(room.key());
        synchronized (lockFor(file)) {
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
        synchronized (lockFor(file)) {
            try {
                return Files.deleteIfExists(file);
            } catch (IOException e) {
                throw new StorageException(ErrorMessage.UNABLE_TO_DELETE, e);
            }
        }
    }

    private Object lockFor(Path file) {
        return locks.computeIfAbsent(file.toString(), name -> new Object());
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
            List<String> cells = List.of(Arrays.copyOfRange(fields, FIRST_CELL, fields.length));
            if ((!fields[2].isEmpty() && !fields[2].matches(Patterns.SYMBOL))
                    || cells.stream().anyMatch(cell -> !cell.isEmpty() && !cell.matches(Patterns.SYMBOL))) {
                throw new StorageException(ErrorMessage.UNABLE_TO_READ,
                        new IOException("Invalid cell value in " + file.getFileName()));
            }
            return new Room(fields[0], Boolean.parseBoolean(fields[1]), fields[2], cells);
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_READ, e);
        }
    }
}
