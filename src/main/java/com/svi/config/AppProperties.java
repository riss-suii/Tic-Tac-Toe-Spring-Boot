package com.svi.config;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "tictactoe")
public record AppProperties(@NotNull Path recordsPath, @NotEmpty List<String> corsAllowedOrigins,
                          @NotNull Duration roomTtl) {
}
