package com.example.connect4.controller;

import com.example.connect4.html.HtmlDocument;
import com.example.connect4.service.GameService;
import com.example.connect4.service.game.ConnectFourGame;
import com.example.connect4.service.game.GameState;
import com.example.connect4.view.BoardComponent;
import com.example.connect4.view.FooterComponent;
import com.example.connect4.view.HeaderComponent;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/game")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<?> gamePage() {
        return gameService.currentGame()
                .map(game -> {
                    String html = HtmlDocument.of("Connect Four")
                            .add(
                                    new HeaderComponent("Connect Four", headerLabel(game)),
                                    new BoardComponent(game),
                                    new FooterComponent()
                            )
                            .toHtml();
                    return ResponseEntity.ok(html);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.FOUND)
                        .header(HttpHeaders.LOCATION, "/config")
                        .build());
    }

    @PostMapping("/drop")
    public ResponseEntity<Void> drop(@RequestParam int column) {
        gameService.currentGame().ifPresent(game -> {
            if (game.isDropPossible(column, game.getCurrentColor())) {
                game.drop(column);
            }
        });
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, "/game")
                .build();
    }

    private static String headerLabel(ConnectFourGame game) {
        GameState state = game.getGameState();
        if (state == GameState.RedWin)    return "Red wins!";
        if (state == GameState.YellowWin) return "Yellow wins!";
        if (state == GameState.Draw)      return "Draw!";
        return game.getCurrentColor().name() + "'s turn";
    }
}
