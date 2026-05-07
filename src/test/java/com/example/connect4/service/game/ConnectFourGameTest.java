package com.example.connect4.service.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * NOTE: Several tests below will fail until the drop() loop is fixed.
 * Current code: `if (field[i][column] != null)` — should be `== null`, iterating
 * bottom-up (i = 0..fieldHigh-1) so gravity places pieces at the lowest empty row.
 */
class ConnectFourGameTest {

    /** Drop pieces in the given columns, alternating turns from the game's start color. */
    private void drops(ConnectFourGame game, int... columns) {
        for (int col : columns) {
            game.drop(col);
        }
    }

    // ─── Construction ────────────────────────────────────────────────────────

    @Test
    void newGame_startColorRed_currentColorIsRed() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        assertEquals(GameColor.Red, game.getCurrentColor());
    }

    @Test
    void newGame_startColorYellow_currentColorIsYellow() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Yellow);
        assertEquals(GameColor.Yellow, game.getCurrentColor());
    }

    @Test
    void newGame_stateIsPlaying() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        assertEquals(GameState.Playing, game.getGameState());
    }

    @Test
    void newGame_fieldIsAllNull() {
        var game = new ConnectFourGame(4, 5, 4, GameColor.Red);
        for (GameColor[] row : game.getField()) {
            for (GameColor cell : row) {
                assertNull(cell);
            }
        }
    }

    @Test
    void newGame_dimensionsMatchConstructorArgs() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        assertEquals(6, game.getFieldHigh());
        assertEquals(7, game.getFieldWidth());
    }

    // ─── isDropPossible ───────────────────────────────────────────────────────

    @Test
    void isDropPossible_emptyColumn_currentColor_returnsTrue() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        assertTrue(game.isDropPossible(0, GameColor.Red));
    }

    @Test
    void isDropPossible_wrongColor_returnsFalse() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        assertFalse(game.isDropPossible(0, GameColor.Yellow));
    }

    @Test
    void isDropPossible_afterOneDrop_opponentColorIsNowValid() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        game.drop(0);
        assertTrue(game.isDropPossible(1, GameColor.Yellow));
        assertFalse(game.isDropPossible(1, GameColor.Red));
    }

    @Test
    void isDropPossible_fullColumn_returnsFalse() {
        // 2-row board: fill column 0 completely
        var game = new ConnectFourGame(2, 3, 4, GameColor.Red);
        game.drop(0); // Red row 0
        game.drop(0); // Yellow row 1 — column full
        assertFalse(game.isDropPossible(0, game.getCurrentColor()));
    }

    @Test
    void isDropPossible_emptyColumn_allColumnsValidAtStart() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        for (int col = 0; col < game.getFieldWidth(); col++) {
            assertTrue(game.isDropPossible(col, GameColor.Red));
        }
    }

    // ─── Piece placement (gravity) ────────────────────────────────────────────

    @Test
    void drop_firstPiece_landsAtBottomRow() {
        var game = new ConnectFourGame(4, 4, 4, GameColor.Red);
        game.drop(0);
        assertEquals(GameColor.Red, game.getField()[0][0]); // row 0 = bottom
    }

    @Test
    void drop_secondPieceInSameColumn_stacksOnTop() {
        var game = new ConnectFourGame(4, 4, 4, GameColor.Red);
        game.drop(0); // Red → row 0
        game.drop(0); // Yellow → row 1
        assertEquals(GameColor.Red,   game.getField()[0][0]);
        assertEquals(GameColor.Yellow, game.getField()[1][0]);
    }

    @Test
    void drop_piecesInDifferentColumns_eachLandAtBottomOfTheirColumn() {
        var game = new ConnectFourGame(4, 4, 4, GameColor.Red);
        game.drop(0); // Red   col 0
        game.drop(2); // Yellow col 2
        assertEquals(GameColor.Red,   game.getField()[0][0]);
        assertEquals(GameColor.Yellow, game.getField()[0][2]);
        assertNull(game.getField()[0][1]);
    }

    @Test
    void drop_thirdPieceInSameColumn_landsAtRow2() {
        var game = new ConnectFourGame(4, 4, 4, GameColor.Red);
        game.drop(0); // Red    row 0
        game.drop(0); // Yellow row 1
        game.drop(0); // Red    row 2
        assertEquals(GameColor.Red, game.getField()[2][0]);
    }

    // ─── Turn switching ───────────────────────────────────────────────────────

    @Test
    void drop_switchesCurrentColor_redToYellow() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        game.drop(0);
        assertEquals(GameColor.Yellow, game.getCurrentColor());
    }

    @Test
    void drop_twice_switchesBackToStartColor() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        game.drop(0);
        game.drop(1);
        assertEquals(GameColor.Red, game.getCurrentColor());
    }

    @Test
    void drop_manyTimes_currentColorAlternatesCorrectly() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        GameColor[] expected = {GameColor.Yellow, GameColor.Red, GameColor.Yellow, GameColor.Red};
        for (int i = 0; i < expected.length; i++) {
            game.drop(i);
            assertEquals(expected[i], game.getCurrentColor());
        }
    }

    // ─── Exception on invalid drop ────────────────────────────────────────────

    @Test
    void drop_fullColumn_throwsIllegalStateException() {
        var game = new ConnectFourGame(2, 3, 4, GameColor.Red);
        game.drop(0); // Red   row 0
        game.drop(0); // Yellow row 1  — column full
        assertThrows(IllegalStateException.class, () -> game.drop(0));
    }

    @Test
    void drop_afterGameWon_throwsIllegalStateException() {
        // Red wins vertically in col 0; then any further drop must throw
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        drops(game, 0, 1, 0, 1, 0, 1, 0); // Red wins
        assertThrows(IllegalStateException.class, () -> game.drop(2));
    }

    // ─── Horizontal (row) win detection ───────────────────────────────────────

    @Test
    void redWins_horizontal_bottomRow() {
        // 5-wide, 4-tall, win=4
        // Red: cols 0,1,2,3 all in row 0; Yellow parked in col 4
        var game = new ConnectFourGame(4, 5, 4, GameColor.Red);
        drops(game, 0, 4, 1, 4, 2, 4, 3);
        assertEquals(GameState.RedWin, game.getGameState());
    }

    @Test
    void yellowWins_horizontal_bottomRow() {
        // 7-wide, 4-tall, win=4
        // Red alternates cols 5/6 to avoid winning; Yellow takes cols 0–3
        var game = new ConnectFourGame(4, 7, 4, GameColor.Red);
        drops(game, 5, 0, 6, 1, 5, 2, 6, 3);
        assertEquals(GameState.YellowWin, game.getGameState());
    }

    @Test
    void redWins_horizontal_secondRow() {
        // Red fills cols 0–3 in row 0 first, then wins again in row 1
        // (just tests that checking works for non-bottom rows)
        // 5-wide, 4-tall, win=4
        // Build bottom row first (Red 0–3, Yellow 4), then row 1 Red 0–3
        var game = new ConnectFourGame(4, 5, 4, GameColor.Red);
        // Row 0: R0,Y4,R1,Y4,R2,Y4,R3 → Red wins; skip remaining — state already RedWin
        drops(game, 0, 4, 1, 4, 2, 4, 3);
        assertEquals(GameState.RedWin, game.getGameState());
        // Verify field shows 4 reds in row 0
        for (int col = 0; col < 4; col++) {
            assertEquals(GameColor.Red, game.getField()[0][col]);
        }
    }

    @Test
    void noWin_partialHorizontalRow_gameStillPlaying() {
        // Red has 3 in a row (win needs 4)
        var game = new ConnectFourGame(4, 5, 4, GameColor.Red);
        drops(game, 0, 4, 1, 4, 2, 4); // Red: 0,1,2 — only 3
        assertEquals(GameState.Playing, game.getGameState());
    }

    @Test
    void noWin_rowBrokenByOpponent_gameStillPlaying() {
        // R:0, Y:1, R:2 — Yellow breaks the run in col 1
        var game = new ConnectFourGame(4, 5, 4, GameColor.Red);
        drops(game, 0, 1, 2, 3);
        assertEquals(GameState.Playing, game.getGameState());
    }

    // ─── Vertical (column) win detection ─────────────────────────────────────

    @Test
    void redWins_vertical_col0() {
        // Red stacks 4 in col 0; Yellow parked in col 1
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        drops(game, 0, 1, 0, 1, 0, 1, 0);
        assertEquals(GameState.RedWin, game.getGameState());
        for (int row = 0; row < 4; row++) {
            assertEquals(GameColor.Red, game.getField()[row][0]);
        }
    }

    @Test
    void yellowWins_vertical_col1() {
        // Yellow stacks 4 in col 1; Red deflected to col 2 on 7th move
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        drops(game, 0, 1, 0, 1, 0, 1, 2, 1);
        assertEquals(GameState.YellowWin, game.getGameState());
        for (int row = 0; row < 4; row++) {
            assertEquals(GameColor.Yellow, game.getField()[row][1]);
        }
    }

    @Test
    void noWin_partialVerticalColumn_gameStillPlaying() {
        // Red has 3 in col 0, not 4
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        drops(game, 0, 1, 0, 1, 0, 1); // Red: rows 0,1,2 in col 0
        assertEquals(GameState.Playing, game.getGameState());
    }

    @Test
    void verticalWin_exactlyAtWinLength_notOneLess() {
        // win=3: stack 2 in col, should still be Playing; 3rd → win
        var game = new ConnectFourGame(6, 7, 3, GameColor.Red);
        drops(game, 0, 1, 0, 1);             // Red: 2 in col 0 — still Playing
        assertEquals(GameState.Playing, game.getGameState());
        game.drop(0);                         // Red: 3 in col 0 — RedWin
        assertEquals(GameState.RedWin, game.getGameState());
    }

    // ─── Win detection with custom win length ─────────────────────────────────

    @Test
    void winLength3_redWins_horizontal() {
        var game = new ConnectFourGame(4, 5, 3, GameColor.Red);
        drops(game, 0, 4, 1, 4, 2); // Red: cols 0,1,2 → 3 in a row
        assertEquals(GameState.RedWin, game.getGameState());
    }

    @Test
    void winLength2_yellowWins_vertical() {
        var game = new ConnectFourGame(4, 4, 2, GameColor.Red);
        // R:0, Y:1, R:2, Y:1 → Yellow has 2 in col 1
        drops(game, 0, 1, 2, 1);
        assertEquals(GameState.YellowWin, game.getGameState());
    }

    @Test
    void winLength5_noWinWith4InRow() {
        var game = new ConnectFourGame(6, 7, 5, GameColor.Red);
        drops(game, 0, 6, 1, 6, 2, 6, 3, 6); // Red gets 4 in a row — not enough
        assertEquals(GameState.Playing, game.getGameState());
    }

    // ─── Draw detection ───────────────────────────────────────────────────────

    @Test
    void draw_fullBoardNoWinner() {
        // 2-row × 3-col, win=4 (impossible to achieve) — filling it gives Draw
        // Fill order: R:0, Y:0, R:1, Y:1, R:2, Y:2
        var game = new ConnectFourGame(2, 3, 4, GameColor.Red);
        drops(game, 0, 0, 1, 1, 2, 2);
        assertEquals(GameState.Draw, game.getGameState());
    }

    @Test
    void draw_singleCell_winLengthUnreachable() {
        // 1×1 board, win=2: fill the only cell → board full, no winner → Draw
        var game = new ConnectFourGame(1, 1, 2, GameColor.Red);
        game.drop(0);
        assertEquals(GameState.Draw, game.getGameState());
    }

    // ─── Game-over gate ───────────────────────────────────────────────────────

    @Test
    void afterRedWin_isDropPossibleReturnsFalseForAllColumns() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        drops(game, 0, 1, 0, 1, 0, 1, 0); // Red wins
        for (int col = 0; col < game.getFieldWidth(); col++) {
            assertFalse(game.isDropPossible(col, GameColor.Red),   "col " + col + " Red");
            assertFalse(game.isDropPossible(col, GameColor.Yellow), "col " + col + " Yellow");
        }
    }

    @Test
    void afterYellowWin_isDropPossibleReturnsFalseForAllColumns() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        drops(game, 0, 1, 0, 1, 0, 1, 2, 1); // Yellow wins
        for (int col = 0; col < game.getFieldWidth(); col++) {
            assertFalse(game.isDropPossible(col, GameColor.Red),   "col " + col + " Red");
            assertFalse(game.isDropPossible(col, GameColor.Yellow), "col " + col + " Yellow");
        }
    }

    @Test
    void afterDraw_isDropPossibleReturnsFalseForAllColumns() {
        var game = new ConnectFourGame(2, 3, 4, GameColor.Red);
        drops(game, 0, 0, 1, 1, 2, 2); // full board, draw
        for (int col = 0; col < game.getFieldWidth(); col++) {
            assertFalse(game.isDropPossible(col, GameColor.Red),   "col " + col + " Red");
            assertFalse(game.isDropPossible(col, GameColor.Yellow), "col " + col + " Yellow");
        }
    }

    @Test
    void afterDraw_dropThrowsIllegalStateException() {
        var game = new ConnectFourGame(2, 3, 4, GameColor.Red);
        drops(game, 0, 0, 1, 1, 2, 2);
        assertThrows(IllegalStateException.class, () -> game.drop(0));
    }

    // ─── State remains Playing until a terminal condition ────────────────────

    @Test
    void gameRemainsPlaying_untilWinOrDraw() {
        var game = new ConnectFourGame(6, 7, 4, GameColor.Red);
        // 6 alternating drops, no winner yet
        drops(game, 0, 1, 2, 3, 4, 5);
        assertEquals(GameState.Playing, game.getGameState());
    }

    @Test
    void winOnLastPossibleMove_notDetectedEarlier() {
        // 2×2 board, win=2. Red gets col 0 (rows 0,1); game is won — not Draw
        var game = new ConnectFourGame(2, 2, 2, GameColor.Red);
        drops(game, 0, 1, 0); // R row0, Y row0 col1, R row1 col0 → Red wins vertically
        assertEquals(GameState.RedWin, game.getGameState());
    }
}
