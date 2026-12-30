package com.svi.controller;

import com.svi.dto.request.SignalRequest;
import com.svi.dto.response.signal.SignalResponse;
import com.svi.service.SignalService;
import com.svi.validation.Limits;
import com.svi.validation.Patterns;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/signals")
public class SignalController {
    private final SignalService service;

    public SignalController(SignalService service) {
        this.service = service;
    }

    @PostMapping("/rematch/{key}")
    public SignalResponse rematch(@PathVariable("key") @Pattern(regexp = Patterns.GAME_KEY) String key,
                                  @Valid @RequestBody SignalRequest request) {
        return service.rematch(key, request);
    }

    @PostMapping("/leave/{key}")
    public SignalResponse leave(@PathVariable("key") @Pattern(regexp = Patterns.GAME_KEY) String key,
                                @Valid @RequestBody SignalRequest request) {
        return service.leave(key, request);
    }

    @GetMapping("/{key}")
    public SignalResponse signals(@PathVariable("key") @Pattern(regexp = Patterns.GAME_KEY) String key,
                                  @RequestParam("round") @Min(Limits.MIN_ROUND) @Max(Limits.MAX_ROUND) int round) {
        return service.signals(key, round);
    }
}
