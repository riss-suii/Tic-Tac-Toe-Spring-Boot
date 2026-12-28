package com.svi.controller;

import com.svi.service.MultiplayerService;
import com.svi.validation.Limits;
import com.svi.validation.Patterns;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Plain-text endpoints kept for the existing game frontend. New clients use /api/v1/rooms. */
@RestController
@RequestMapping(path = "/api/v1/multiplayer", produces = MediaType.TEXT_PLAIN_VALUE)
public class MultiplayerController {
    private final MultiplayerService service;

    public MultiplayerController(MultiplayerService service) {
        this.service = service;
    }

    @GetMapping("/createGame")
    public String createGame(@RequestParam("key") @Pattern(regexp = Patterns.GAME_KEY) String key) {
        return service.createGame(key);
    }

    @GetMapping("/move")
    public String move(@RequestParam("key") @Pattern(regexp = Patterns.GAME_KEY) String key,
                       @RequestParam("tile") @Pattern(regexp = Patterns.SYMBOL) String tile,
                       @RequestParam("y") @Min(Limits.MIN_COORDINATE) @Max(Limits.MAX_COORDINATE) int y,
                       @RequestParam("x") @Min(Limits.MIN_COORDINATE) @Max(Limits.MAX_COORDINATE) int x) {
        return service.move(key, tile, y, x);
    }

    @GetMapping("/reset")
    public String reset(@RequestParam("key") @Pattern(regexp = Patterns.GAME_KEY) String key) {
        return service.reset(key);
    }

    @GetMapping("/check")
    public String check(@RequestParam("key") @Pattern(regexp = Patterns.GAME_KEY) String key) {
        return service.check(key);
    }

    @GetMapping("/board")
    public String board(@RequestParam("key") @Pattern(regexp = Patterns.GAME_KEY) String key) {
        return service.board(key);
    }
}
