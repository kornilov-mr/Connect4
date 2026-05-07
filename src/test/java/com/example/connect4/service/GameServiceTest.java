package com.example.connect4.service;

import com.example.connect4.service.game.ConnectFourGame;
import com.example.connect4.service.game.GameColor;
import com.example.connect4.service.game.GameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GameServiceTest {

    private GameService service;

    @BeforeEach
    void setUp() {
        service = new GameService();
    }

    @Test
    void currentGame_initially_isEmpty() {
        assertThat(service.currentGame()).isEmpty();
    }

    @Test
    void createGame_returnsNonNullGame() {
        ConnectFourGame game = service.createGame(7, 6, 4);
        assertThat(game).isNotNull();
    }

    @Test
    void createGame_setsCorrectDimensions() {
        service.createGame(8, 5, 3);
        ConnectFourGame game = service.currentGame().orElseThrow();
        assertThat(game.getFieldWidth()).isEqualTo(8);
        assertThat(game.getFieldHigh()).isEqualTo(5);
    }

    @Test
    void createGame_gameStartsInPlayingState() {
        service.createGame(7, 6, 4);
        assertThat(service.currentGame().orElseThrow().getGameState()).isEqualTo(GameState.Playing);
    }

    @Test
    void createGame_gameStartsWithRedsTurn() {
        service.createGame(7, 6, 4);
        assertThat(service.currentGame().orElseThrow().getCurrentColor()).isEqualTo(GameColor.Red);
    }

    @Test
    void createGame_fieldIsEmpty() {
        service.createGame(7, 6, 4);
        GameColor[][] field = service.currentGame().orElseThrow().getField();
        for (GameColor[] row : field) {
            for (GameColor cell : row) {
                assertThat(cell).isNull();
            }
        }
    }

    @Test
    void currentGame_afterCreate_returnsGame() {
        service.createGame(7, 6, 4);
        assertThat(service.currentGame()).isPresent();
    }

    @Test
    void createGame_replacesExistingGame() {
        ConnectFourGame first = service.createGame(7, 6, 4);
        ConnectFourGame second = service.createGame(5, 5, 3);
        assertThat(service.currentGame().orElseThrow()).isSameAs(second);
        assertThat(service.currentGame().orElseThrow()).isNotSameAs(first);
    }

    @Test
    void createGame_replacedGame_hasDifferentDimensions() {
        service.createGame(7, 6, 4);
        service.createGame(10, 8, 5);
        ConnectFourGame game = service.currentGame().orElseThrow();
        assertThat(game.getFieldWidth()).isEqualTo(10);
        assertThat(game.getFieldHigh()).isEqualTo(8);
    }
}
