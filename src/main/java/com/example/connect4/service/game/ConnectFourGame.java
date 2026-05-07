package com.example.connect4.service.game;

import java.util.Arrays;

public class ConnectFourGame {
    private final GameColor[][] field;
    private final int fieldHigh;
    private final int fieldWidth;
    private final int gameWinningLength;

    private GameColor currentColor;
    private GameState gameState = GameState.Playing;
    private int lastDropRow = -1;
    private int lastDropCol = -1;

    public ConnectFourGame(int fieldHigh, int fieldWidth, int gameWinningLength, GameColor startColor) {
        this.fieldHigh = fieldHigh;
        this.fieldWidth = fieldWidth;
        this.gameWinningLength = gameWinningLength;
        this.field = new GameColor[fieldHigh][fieldWidth];
        this.currentColor = startColor;
    }

    public boolean isDropPossible(int column, GameColor color) {
        if(!this.gameState.equals(GameState.Playing))
            return false;
        if (!currentColor.equals(color))
            return false;
        return field[fieldHigh - 1][column] == null;
    }

    public void drop(int column) {
        if (!isDropPossible(column, currentColor))
            throw new IllegalStateException("Drop is not possible for the column " + column + "\n"
                    + "game:" + this);
        for (int i = 0; i < fieldHigh; i++) {
            if (field[i][column] == null) {
                field[i][column] = currentColor;
                lastDropRow = i;
                lastDropCol = column;
                break;
            }
        }
        this.gameState = calculateGameState();
        this.currentColor = currentColor.opposite();
    }

    private GameState calculateGameState() {
        for (int row = 0; row < fieldHigh; row++) {
            for (int col = 0; col <= fieldWidth - gameWinningLength; col++) {
                GameColor color = field[row][col];
                if (color == null) continue;
                boolean win = true;
                for (int k = 1; k < gameWinningLength; k++) {
                    if (color != field[row][col + k]) {
                        win = false;
                        break;
                    }
                }
                if (win) {
                    return color == GameColor.Red ? GameState.RedWin : GameState.YellowWin;
                }
            }
        }
        for (int col = 0; col < fieldWidth; col++) {
            for (int row = 0; row <= fieldHigh - gameWinningLength; row++) {
                GameColor color = field[row][col];
                if (color == null) continue;
                boolean win = true;
                for (int k = 1; k < gameWinningLength; k++) {
                    if (color != field[row + k][col]) {
                        win = false;
                        break;
                    }
                }
                if (win) {
                    return color == GameColor.Red ? GameState.RedWin : GameState.YellowWin;
                }
            }
        }
        for (int row = 0; row < fieldHigh; row++) {
            for (int col = 0; col < fieldWidth; col++) {
                if (field[row][col] == null) {
                    return GameState.Playing;
                }
            }
        }
        return GameState.Draw;
    }

    public GameColor[][] getField() {
        return field;
    }

    public int getFieldHigh() {
        return fieldHigh;
    }

    public int getFieldWidth() {
        return fieldWidth;
    }

    public GameColor getCurrentColor() {
        return currentColor;
    }

    public GameState getGameState() {
        return gameState;
    }

    public int getLastDropRow() { return lastDropRow; }
    public int getLastDropCol() { return lastDropCol; }

    @Override
    public String toString() {
        return "ConnectFourCame{" +
                "field=" + Arrays.toString(field) +
                ", fieldHigh=" + fieldHigh +
                ", fieldWidth=" + fieldWidth +
                ", GameWinningLength=" + gameWinningLength +
                ", currentColor=" + currentColor +
                ", gameState=" + gameState +
                '}';
    }
}
