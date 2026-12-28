package com.svi.controller;

import com.svi.dto.response.GameListResponse;
import com.svi.service.PlayerService;
import com.svi.validation.Patterns;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/players")
public class PlayerController {
    private final PlayerService service;

    public PlayerController(PlayerService service) {
        this.service = service;
    }

    @GetMapping("/{playerid}/games")
    public GameListResponse games(@PathVariable("playerid") @Pattern(regexp = Patterns.UUID) String playerId) {
        return service.getGames(playerId);
    }
}
