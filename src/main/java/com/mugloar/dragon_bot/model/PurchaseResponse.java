package com.mugloar.dragon_bot.model;

import lombok.Data;

@Data
public class PurchaseResponse {
    private int gold;
    private int lives;
    private int level;
    private int turn;
    private boolean shoppingSuccess;
}
