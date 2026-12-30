package com.svi.repository.impl;

import com.svi.config.AppProperties;
import com.svi.enums.ErrorMessage;
import com.svi.exception.StorageException;
import com.svi.enums.Symbol;
import com.svi.model.Move;
import com.svi.repository.MoveRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

@Repository
public class FlatFileMoveRepository implements MoveRepository {
    private static final Logger LOG = LoggerFactory.getLogger(FlatFileMoveRepository.class);
    private static final String SUFFIX = ".txt";
    private static final int FIELD_COUNT = 6;

    private final FileLocks locks = new FileLocks();
    private final Path gamesFolder;
    private final Path playersFolder;

    public FlatFileMoveRepository(AppProperties properties) {
        this.gamesFolder = properties.recordsPath().resolve("games");
        this.playersFolder = properties.recordsPath().resolve("players");
    }

    @Override
    public boolean isAvailable() {
        try {
            Files.createDirectories(gamesFolder);
            Files.delete(Files.createTempFile(gamesFolder, "health", ".tmp"));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public void save(Move move) {
        String record = String.join(",", move.gameId(), move.playerId(), move.playerName(), move.symbol().name(),
                Integer.toString(move.location()), move.dateSave());
        synchronized (locks.forFile(gameFile(move.gameId()))) {
            append(gameFile(move.gameId()), record);
            synchronized (locks.forFile(playerFile(move.playerId()))) {
                if (!findGameIdsByPlayer(move.playerId()).contains(move.gameId())) {
                    append(playerFile(move.playerId()), move.gameId());
                }
            }
        }
    }

    @Override
    public List<Move> findByGame(String gameId) {
        synchronized (locks.forFile(gameFile(gameId))) {
            return readLines(gameFile(gameId)).stream()
                    .map(this::parse)
                    .filter(Objects::nonNull)
                    .toList();
        }
    }

    @Override
    public List<String> findGameIdsByPlayer(String playerId) {
        synchronized (locks.forFile(playerFile(playerId))) {
            return readLines(playerFile(playerId)).stream()
                    .filter(FlatFileMoveRepository::isUuid)
                    .map(line -> line.toLowerCase(Locale.ROOT))
                    .toList();
        }
    }

    private static boolean isUuid(String line) {
        try {
            UUID.fromString(line);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private Move parse(String line) {
        String[] fields = line.split(",", -1);
        if (fields.length != FIELD_COUNT || !fields[4].matches("[0-8]")) {
            LOG.warn("Skipping invalid move record");
            return null;
        }
        Symbol symbol;
        try {
            symbol = Symbol.valueOf(fields[3]);
        } catch (IllegalArgumentException e) {
            LOG.warn("Skipping invalid move record");
            return null;
        }
        return new Move(fields[0], fields[1], fields[2], symbol, Integer.parseInt(fields[4]), fields[5]);
    }

    private Path gameFile(String gameId) {
        return fileIn(gamesFolder, gameId);
    }

    private Path playerFile(String playerId) {
        return fileIn(playersFolder, playerId);
    }

    private Path fileIn(Path folder, String id) {
        return folder.resolve(id.toLowerCase(Locale.ROOT) + SUFFIX);
    }

    private void append(Path file, String line) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_SAVE, e);
        }
    }

    private List<String> readLines(Path file) {
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines.map(String::trim).filter(line -> !line.isEmpty()).toList();
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_READ, e);
        }
    }
}
