package com.example.connect4.controller;

import com.example.connect4.service.GameService;
import com.example.connect4.service.game.ConnectFourGame;
import com.example.connect4.service.game.GameColor;
import com.example.connect4.service.game.GameState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GameController.class)
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameService gameService;

    @Test
    void getGame_noGame_redirectsToConfig() throws Exception {
        when(gameService.currentGame()).thenReturn(Optional.empty());

        mockMvc.perform(get("/game"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "/config"));
    }

    @Test
    void getGame_withGame_returns200() throws Exception {
        when(gameService.currentGame()).thenReturn(Optional.of(freshGame()));

        mockMvc.perform(get("/game"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"));
    }

    @Test
    void getGame_showsRedTurn() throws Exception {
        when(gameService.currentGame()).thenReturn(Optional.of(freshGame()));

        mockMvc.perform(get("/game"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Red")));
    }

    @Test
    void getGame_showsYellowTurnAfterOneDrop() throws Exception {
        ConnectFourGame game = freshGame();
        game.drop(0);
        when(gameService.currentGame()).thenReturn(Optional.of(game));

        mockMvc.perform(get("/game"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Yellow")));
    }

    @Test
    void getGame_afterRedWins_showsWinMessage() throws Exception {
        ConnectFourGame game = freshGame();
        // Red wins horizontally in columns 0-3, Yellow blocks in column 4 each time
        game.drop(0); game.drop(4);
        game.drop(1); game.drop(4);
        game.drop(2); game.drop(4);
        game.drop(3); // Red wins
        when(gameService.currentGame()).thenReturn(Optional.of(game));

        mockMvc.perform(get("/game"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Red wins")));
    }

    @Test
    void postDrop_validColumn_redirectsToGame() throws Exception {
        ConnectFourGame game = freshGame();
        when(gameService.currentGame()).thenReturn(Optional.of(game));

        mockMvc.perform(post("/game/drop").param("column", "0"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "/game"));
    }

    @Test
    void postDrop_validColumn_dropsThePiece() throws Exception {
        ConnectFourGame game = freshGame();
        when(gameService.currentGame()).thenReturn(Optional.of(game));

        mockMvc.perform(post("/game/drop").param("column", "3"));

        assertThat(game.getField()[0][3]).isEqualTo(GameColor.Red);
    }

    @Test
    void postDrop_validColumn_switchesTurn() throws Exception {
        ConnectFourGame game = freshGame();
        when(gameService.currentGame()).thenReturn(Optional.of(game));

        mockMvc.perform(post("/game/drop").param("column", "0"));

        assertThat(game.getCurrentColor()).isEqualTo(GameColor.Yellow);
    }

    @Test
    void postDrop_noGame_redirectsToGame() throws Exception {
        when(gameService.currentGame()).thenReturn(Optional.empty());

        mockMvc.perform(post("/game/drop").param("column", "0"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "/game"));
    }

    @Test
    void postDrop_fullColumn_doesNotDropAndRedirects() throws Exception {
        ConnectFourGame game = new ConnectFourGame(4, 7, 5, GameColor.Red);
        game.drop(0); game.drop(6);
        game.drop(0); game.drop(6);
        game.drop(0); game.drop(6);
        game.drop(0); game.drop(6);
        when(gameService.currentGame()).thenReturn(Optional.of(game));

        mockMvc.perform(post("/game/drop").param("column", "0"))
                .andExpect(status().isFound());
    }

    @Test
    void postDrop_afterWin_doesNotThrow() throws Exception {
        ConnectFourGame game = freshGame();
        game.drop(0); game.drop(4);
        game.drop(1); game.drop(4);
        game.drop(2); game.drop(4);
        game.drop(3); // Red wins
        when(gameService.currentGame()).thenReturn(Optional.of(game));

        mockMvc.perform(post("/game/drop").param("column", "0"))
                .andExpect(status().isFound());

        assertThat(game.getGameState()).isEqualTo(GameState.RedWin);
    }

    private static ConnectFourGame freshGame() {
        return new ConnectFourGame(6, 7, 4, GameColor.Red);
    }
}
