package com.svi.dto.request;

import com.svi.enums.Symbol;
import com.svi.validation.Limits;
import com.svi.validation.Patterns;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record DiceRollRequest(
        @NotNull @Pattern(regexp = Patterns.GAME_KEY) String key,
        @NotNull Symbol tile,
        @NotNull @Min(Limits.MIN_ROUND) @Max(Limits.MAX_ROUND) Integer round) {
}
