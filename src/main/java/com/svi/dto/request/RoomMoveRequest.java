package com.svi.dto.request;

import com.svi.validation.Limits;
import com.svi.validation.Patterns;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record RoomMoveRequest(
        @NotNull @Pattern(regexp = Patterns.SYMBOL) String tile,
        @NotNull @Min(Limits.MIN_COORDINATE) @Max(Limits.MAX_COORDINATE) Integer row,
        @NotNull @Min(Limits.MIN_COORDINATE) @Max(Limits.MAX_COORDINATE) Integer column) {
}
