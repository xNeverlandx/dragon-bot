package com.mugloar.dragon_bot.model;

import lombok.Data;

@Data
public class Ad {
    private String adId;
    private String message;
    private int reward;
    private int expiresIn;
    private String probability;
    private Integer encrypted;
}
