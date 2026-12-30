package com.svi.controller;

import com.svi.dto.request.RoomMoveRequest;
import com.svi.dto.response.room.RoomListResponse;
import com.svi.dto.response.room.RoomResponse;
import com.svi.dto.response.room.SeatResponse;
import com.svi.service.RoomService;
import com.svi.validation.Limits;
import com.svi.validation.Patterns;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/rooms")
public class RoomController {
    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }

    @GetMapping
    public RoomListResponse list(@RequestParam(defaultValue = "0") @Min(0) @Max(Limits.MAX_PAGE) int page,
                                 @RequestParam(defaultValue = "20") @Min(1) @Max(Limits.MAX_PAGE_SIZE) int size) {
        return service.list(page, size);
    }

    @GetMapping("/{key}")
    public RoomResponse get(@PathVariable("key") @Pattern(regexp = Patterns.GAME_KEY) String key) {
        return service.get(key);
    }

    @PostMapping("/{key}/players")
    @ResponseStatus(HttpStatus.CREATED)
    public SeatResponse join(@PathVariable("key") @Pattern(regexp = Patterns.GAME_KEY) String key) {
        return service.join(key);
    }

    @PostMapping("/{key}/moves")
    public RoomResponse move(@PathVariable("key") @Pattern(regexp = Patterns.GAME_KEY) String key,
                             @Valid @RequestBody RoomMoveRequest request) {
        return service.move(key, request);
    }

    @DeleteMapping("/{key}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("key") @Pattern(regexp = Patterns.GAME_KEY) String key) {
        service.delete(key);
    }
}
