package com.svi.repository.impl;

import com.svi.config.AppProperties;
import com.svi.constant.ErrorMessage;
import com.svi.exception.StorageException;
import com.svi.model.Move;
import com.svi.repository.MoveRepository;
import com.svi.validation.Patterns;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

@Repository
public class FlatFileMoveRepository implements MoveRepository {
    private static final Logger LOG = LoggerFactory.getLogger(FlatFileMoveRepository.class);
    private static final String SUFFIX = ".txt";
    private static final int FIELD_COUNT = 6;

    private final Path folder;

    public FlatFileMoveRepository(AppProperties properties) {
        this.folder = properties.recordsPath();
    }

    @Override
    public boolean isAvailable() {
        try {
            Files.createDirectories(folder);
            Files.delete(Files.createTempFile(folder, "health", ".tmp"));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public synchronized void save(Move move) {
        String record = String.join(",", move.gameId(), move.playerId(), move.playerName(), move.symbol(),
                Integer.toString(move.location()), move.dateSave());
        append(move.gameId(), record);
        if (!findGameIdsByPlayer(move.playerId()).contains(move.gameId())) {
            append(move.playerId(), move.gameId());
        }
    }

    @Override
    public synchronized List<Move> findByGame(String gameId) {
        return readLines(gameId).stream()
                .map(this::parse)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public synchronized List<String> findGameIdsByPlayer(String playerId) {
        return readLines(playerId).stream()
                .filter(line -> line.matches(Patterns.UUID))
                .map(line -> line.toLowerCase(Locale.ROOT))
                .toList();
    }

    private Move parse(String line) {
        String[] fields = line.split(",", -1);
        if (fields.length != FIELD_COUNT || !fields[3].matches(Patterns.SYMBOL) || !fields[4].matches("[0-8]")) {
            LOG.warn("Skipping invalid move record: {}", line);
            return null;
        }
        return new Move(fields[0], fields[1], fields[2], fields[3], Integer.parseInt(fields[4]), fields[5]);
    }

    private Path fileFor(String id) {
        return folder.resolve(id.toLowerCase(Locale.ROOT) + SUFFIX);
    }

    private void append(String id, String line) {
        try {
            Files.createDirectories(folder);
            Files.writeString(fileFor(id), line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.UNABLE_TO_SAVE, e);
        }
    }

    private List<String> readLines(String id) {
        Path file = fileFor(id);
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
