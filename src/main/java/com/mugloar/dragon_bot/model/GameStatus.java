package com.mugloar.dragon_bot.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameStatus {
    private String gameId;
    private int score;
    private int gold;
    private int lives;
    private int turn;
    private String lastMission;
    private boolean running;
    private String lastAction;
    private String lastActionDetail;

    public GameStatus(String gameId, int score, int gold, int lives,
                      int turn, String lastMission, boolean running) {
        this(gameId, score, gold, lives, turn, lastMission, running, "", "");
    }
}
