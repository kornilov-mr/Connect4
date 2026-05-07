package com.example.connect4.service.game;

public enum GameColor {
    Yellow, Red;
    public GameColor opposite(){
        return this.equals(Yellow) ? Red : Yellow;
    }
}
