package com.example.connect4.view;

import com.example.connect4.html.CssLoader;
import com.example.connect4.html.HtmlComponent;
import com.example.connect4.html.tags.*;
import com.example.connect4.service.game.ConnectFourGame;
import com.example.connect4.service.game.GameColor;
import com.example.connect4.service.game.GameState;

public class BoardComponent implements HtmlComponent {

    private final ConnectFourGame game;

    public BoardComponent(ConnectFourGame game) {
        this.game = game;
    }

    @Override
    public Tag render() {
        return new Main().withClass("board-wrapper")
                .add(
                        new Section().withClass("board-section")
                                .add(
                                        new H(2).withClass("board-title").text("Game Board"),
                                        new Div().withClass("board-area")
                                                .add(buildDropForm(), buildGrid()),
                                        buildStatus(),
                                        new Div().withClass("actions")
                                                .add(
                                                        new A().href("/config")
                                                                .withClass("btn")
                                                                .withClass("btn-secondary")
                                                                .text("New Game")
                                                )
                                )
                );
    }

    private Tag buildDropForm() {
        boolean playing = game.getGameState() == GameState.Playing;
        Tag form = new Form()
                .attr("method", "post")
                .attr("action", "/game/drop")
                .withClass("drop-row")
                .style("grid-template-columns", "repeat(" + game.getFieldWidth() + ", 1fr)");

        for (int col = 0; col < game.getFieldWidth(); col++) {
            boolean canDrop = playing && game.isDropPossible(col, game.getCurrentColor());
            Tag btn = new Button()
                    .type("submit")
                    .name("column")
                    .value(String.valueOf(col))
                    .withClass("drop-btn");
            if (!canDrop) {
                btn.attr("disabled", "");
            }
            form.add(btn.text("↓"));
        }
        return form;
    }

    private Tag buildGrid() {
        Tag grid = new Div().withClass("board-grid")
                .style("grid-template-columns", "repeat(" + game.getFieldWidth() + ", 1fr)");

        GameColor[][] field = game.getField();
        for (int row = game.getFieldHigh() - 1; row >= 0; row--) {
            for (int col = 0; col < game.getFieldWidth(); col++) {
                grid.add(buildCell(field[row][col], row, col));
            }
        }
        return new Div().withClass("board-clip").add(grid);
    }

    private Tag buildCell(GameColor color, int row, int col) {
        Tag cell = new Div().withClass("cell");
        if (color == null) return cell;

        String pieceColor = (color == GameColor.Red) ? "piece-red" : "piece-yellow";
        Tag piece = new Div().withClass("piece").withClass(pieceColor);
        if (row == game.getLastDropRow() && col == game.getLastDropCol()) {
            piece.withClass("piece-new");
        }
        return cell.add(piece);
    }

    private Tag buildStatus() {
        GameState state = game.getGameState();
        String message;
        String modifier;
        if (state == GameState.RedWin) {
            message = "Red wins!";
            modifier = "game-status--red";
        } else if (state == GameState.YellowWin) {
            message = "Yellow wins!";
            modifier = "game-status--yellow";
        } else if (state == GameState.Draw) {
            message = "It's a draw!";
            modifier = "game-status--draw";
        } else {
            message = game.getCurrentColor().name() + "'s turn";
            modifier = "game-status--" + game.getCurrentColor().name().toLowerCase();
        }
        return new P().withClass("game-status").withClass(modifier).text(message);
    }

    @Override
    public String css() {
        return CssLoader.load("/css/board.css");
    }
}
