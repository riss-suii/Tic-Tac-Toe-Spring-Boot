package com.svi.dto.request;

import com.svi.validation.Limits;
import com.svi.validation.Patterns;
import com.svi.validation.ValidDateTime;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record SaveMoveRequest(
        @NotNull @Pattern(regexp = Patterns.UUID) String gameid,
        @NotNull @Pattern(regexp = Patterns.UUID) String playerid,
        @NotNull @Pattern(regexp = Patterns.PLAYER_NAME) String playerName,
        @NotNull @Pattern(regexp = Patterns.SYMBOL) String symbol,
        @NotNull @Min(Limits.MIN_LOCATION) @Max(Limits.MAX_LOCATION) Integer location,
        @NotNull @ValidDateTime String datesave) {
}
