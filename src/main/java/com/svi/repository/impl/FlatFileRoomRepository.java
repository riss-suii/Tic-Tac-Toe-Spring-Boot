package com.svi.repository.impl;

import com.svi.config.AppProperties;
import com.svi.constant.ErrorMessage;
import com.svi.exception.StorageException;
import com.svi.model.Room;
import com.svi.repository.RoomRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Repository;

/** One file per room, one line: key,started,lastTile,cell0,...,cell8 */
@Repository
public class FlatFileRoomRepository implements RoomRepository {
    private static final String PREFIX = "room-";
    private static final String SUFFIX = ".txt";
    private static final int FIRST_CELL = 3;

    private final Path folder;

    public FlatFileRoomRepository(AppProperties properties) {
        this.folder = properties.recordsPath().resolve("rooms");
    }

    @Override
    public synchronized Optional<Room> findByKey(String key) {
        Path file = fileFor(key);
        return Files.isRegularFile(file) ? Optional.of(read(file)) : Optional.empty();
    }

    @Override
    public synchronized List<Room> findAll() {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.getFileName().toString().startsWith(PREFIX))
                    .sorted()
                    .map(this::read)
                    .toList();
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_READ, e);
        }
    }

    @Override
    public synchronized void save(Room room) {
        String line = String.join(",", room.key(), Boolean.toString(room.started()), room.lastTile(),
                String.join(",", room.cells()));
        try {
            Files.createDirectories(folder);
            Files.writeString(fileFor(room.key()), line);
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_SAVE, e);
        }
    }

    @Override
    public synchronized boolean delete(String key) {
        try {
            return Files.deleteIfExists(fileFor(key));
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_SAVE, e);
        }
    }

    private Path fileFor(String key) {
        return folder.resolve(PREFIX + key + SUFFIX);
    }

    private Room read(Path file) {
        try {
            String[] fields = Files.readString(file).split(",", -1);
            List<String> cells = List.of(Arrays.copyOfRange(fields, FIRST_CELL, fields.length));
            return new Room(fields[0], Boolean.parseBoolean(fields[1]), fields[2], cells);
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_READ, e);
        }
    }
}
