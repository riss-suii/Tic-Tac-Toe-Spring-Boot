package com.svi.controller;

import com.svi.dto.request.DiceRollRequest;
import com.svi.dto.response.dice.DiceRollResponse;
import com.svi.service.DiceRollService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dice")
public class DiceRollController {
    private final DiceRollService service;

    public DiceRollController(DiceRollService service) {
        this.service = service;
    }

    @PostMapping(path = "/roll", consumes = MediaType.APPLICATION_JSON_VALUE)
    public DiceRollResponse roll(@Valid @RequestBody DiceRollRequest request) {
        return service.roll(request);
    }
}
