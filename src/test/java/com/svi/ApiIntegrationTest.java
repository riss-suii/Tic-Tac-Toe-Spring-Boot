package com.svi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@ExtendWith(SpringExtension.class)
@SpringBootTest(properties = "tictactoe.records-path=target/test-records")
@AutoConfigureMockMvc
class ApiIntegrationTest {
    private final MockMvc mvc;

    public ApiIntegrationTest(@Autowired MockMvc mvc) {
        this.mvc = mvc;
    }

    @Test
    void savesAMoveAndRejectsTheSameSymbolTwice() throws Exception {
        String game = UUID.randomUUID().toString();
        save(game, "X", 0).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        save(game, "X", 1).andExpect(status().isConflict());
        mvc.perform(get("/api/v1/games/" + game)).andExpect(jsonPath("$.list.length()").value(1));
    }

    @Test
    void returnsTheSameErrorShapeForBadInput() throws Exception {
        save(UUID.randomUUID().toString(), "Z", 0)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("Record could not be saved."));
        mvc.perform(get("/api/v1/games/not-a-uuid")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/nothing")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.msg").value("Record not found."));
    }

    private ResultActions save(String game, String symbol, int location) throws Exception {
        String body = """
                {"gameid":"%s","playerid":"%s","playerName":"Tester","symbol":"%s",
                 "location":%d,"datesave":"2026-12-28 10:00:00"}
                """.formatted(game, UUID.randomUUID(), symbol, location);
        return mvc.perform(post("/api/v1/games/save").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
