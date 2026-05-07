package com.example.connect4.service;

import com.example.connect4.service.game.ConnectFourGame;
import com.example.connect4.service.game.GameColor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GameService {

    private ConnectFourGame currentGame;

    public ConnectFourGame createGame(int fieldWidth, int fieldHeight, int winLength) {
        currentGame = new ConnectFourGame(fieldHeight, fieldWidth, winLength, GameColor.Red);
        return currentGame;
    }

    public Optional<ConnectFourGame> currentGame() {
        return Optional.ofNullable(currentGame);
    }
}
