package com.mugloar.dragon_bot.model;

import lombok.Data;

@Data
public class SolveResponse {
    private boolean success;
    private int lives;
    private int gold;
    private int score;
}
