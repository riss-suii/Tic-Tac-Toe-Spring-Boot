package com.svi.dto.request;

import com.svi.enums.Symbol;
import com.svi.validation.Limits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RoomMoveRequest(
        @NotNull Symbol tile,
        @NotNull @Min(Limits.MIN_COORDINATE) @Max(Limits.MAX_COORDINATE) Integer row,
        @NotNull @Min(Limits.MIN_COORDINATE) @Max(Limits.MAX_COORDINATE) Integer column) {
}
