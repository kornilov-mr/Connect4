package com.example.connect4.controller;

import com.example.connect4.service.GameService;
import com.example.connect4.service.game.ConnectFourGame;
import com.example.connect4.service.game.GameColor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ConfigController.class)
class ConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameService gameService;

    @Test
    void getConfig_returns200WithHtml() throws Exception {
        mockMvc.perform(get("/config"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"));
    }

    @Test
    void getConfig_containsFormWithDefaultValues() throws Exception {
        mockMvc.perform(get("/config"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"7\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"6\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"4\"")));
    }

    @Test
    void getConfig_withParams_showsGivenValues() throws Exception {
        mockMvc.perform(get("/config")
                        .param("fieldWidth", "10")
                        .param("fieldHeight", "8")
                        .param("winLength", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"10\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"8\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"5\"")));
    }

    @Test
    void postConfig_createsGameAndRedirectsToGame() throws Exception {
        ConnectFourGame game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        when(gameService.createGame(anyInt(), anyInt(), anyInt())).thenReturn(game);

        mockMvc.perform(post("/config")
                        .param("fieldWidth", "7")
                        .param("fieldHeight", "6")
                        .param("winLength", "4"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "/game"));

        verify(gameService).createGame(7, 6, 4);
    }

    @Test
    void postConfig_clampsWidthTooLarge() throws Exception {
        ConnectFourGame game = new ConnectFourGame(6, 20, 4, GameColor.Red);
        when(gameService.createGame(anyInt(), anyInt(), anyInt())).thenReturn(game);

        mockMvc.perform(post("/config")
                        .param("fieldWidth", "99")
                        .param("fieldHeight", "6")
                        .param("winLength", "4"))
                .andExpect(status().isFound());

        verify(gameService).createGame(20, 6, 4);
    }

    @Test
    void postConfig_clampsWidthTooSmall() throws Exception {
        ConnectFourGame game = new ConnectFourGame(6, 4, 4, GameColor.Red);
        when(gameService.createGame(anyInt(), anyInt(), anyInt())).thenReturn(game);

        mockMvc.perform(post("/config")
                        .param("fieldWidth", "1")
                        .param("fieldHeight", "6")
                        .param("winLength", "4"))
                .andExpect(status().isFound());

        verify(gameService).createGame(4, 6, 4);
    }

    @Test
    void postConfig_clampsWinLengthToMinDimension() throws Exception {
        ConnectFourGame game = new ConnectFourGame(4, 4, 4, GameColor.Red);
        when(gameService.createGame(anyInt(), anyInt(), anyInt())).thenReturn(game);

        mockMvc.perform(post("/config")
                        .param("fieldWidth", "4")
                        .param("fieldHeight", "4")
                        .param("winLength", "99"))
                .andExpect(status().isFound());

        verify(gameService).createGame(4, 4, 4);
    }
}
