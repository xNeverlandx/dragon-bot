package com.mugloar.dragon_bot.model;

import lombok.Data;

@Data
public class GameState {
    private String gameId;
    private int lives;
    private int gold;
    private int score;
}
