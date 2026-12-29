package com.svi.controller;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.MoveListResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.service.GameService;
import com.svi.validation.Limits;
import com.svi.validation.Patterns;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/games")
public class GameController {
    private final GameService service;

    public GameController(GameService service) {
        this.service = service;
    }

    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public SaveMoveResponse save(@Valid @RequestBody SaveMoveRequest request) {
        return service.saveMove(request);
    }

    @GetMapping("/{gameid}")
    public MoveListResponse moves(@PathVariable("gameid") @Pattern(regexp = Patterns.UUID) String gameId,
                                  @RequestParam(defaultValue = "0") @Min(0) @Max(Limits.MAX_PAGE) int page,
                                  @RequestParam(defaultValue = "20") @Min(1) @Max(Limits.MAX_PAGE_SIZE) int size) {
        return service.getMoves(gameId, page, size);
    }
}
