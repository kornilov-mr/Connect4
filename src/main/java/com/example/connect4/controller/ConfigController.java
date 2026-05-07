package com.example.connect4.controller;

import com.example.connect4.html.HtmlDocument;
import com.example.connect4.service.GameService;
import com.example.connect4.view.ConfigComponent;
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
@RequestMapping("/config")
public class ConfigController {

    private static final int DEFAULT_WIDTH      = 7;
    private static final int DEFAULT_HEIGHT     = 6;
    private static final int DEFAULT_WIN_LENGTH = 4;

    private final GameService gameService;

    public ConfigController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> configPage(
            @RequestParam(defaultValue = "" + DEFAULT_WIDTH)      int fieldWidth,
            @RequestParam(defaultValue = "" + DEFAULT_HEIGHT)     int fieldHeight,
            @RequestParam(defaultValue = "" + DEFAULT_WIN_LENGTH) int winLength
    ) {
        String html = HtmlDocument.of("Connect Four – Configure")
                .add(
                        new HeaderComponent("Connect Four", "New Game"),
                        new ConfigComponent(fieldWidth, fieldHeight, winLength),
                        new FooterComponent()
                )
                .toHtml();

        return ResponseEntity.ok(html);
    }

    @PostMapping
    public ResponseEntity<Void> submitConfig(
            @RequestParam(defaultValue = "" + DEFAULT_WIDTH)      int fieldWidth,
            @RequestParam(defaultValue = "" + DEFAULT_HEIGHT)     int fieldHeight,
            @RequestParam(defaultValue = "" + DEFAULT_WIN_LENGTH) int winLength
    ) {
        int w   = clamp(fieldWidth,  4, 20);
        int h   = clamp(fieldHeight, 4, 20);
        int win = clamp(winLength,   2, Math.min(w, h));

        gameService.createGame(w, h, win);

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, "/game")
                .build();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
