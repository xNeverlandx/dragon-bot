package com.mugloar.dragon_bot.utils;

import org.springframework.stereotype.Component;

@Component
public class ProbabilityMapper {

    public double getProbabilityValue(String probability) {

        if (probability == null) return 0.5;

        return switch (probability) {
            case "Piece of cake" -> 0.95;
            case "Walk in the park" -> 0.9;
            case "Quite likely" -> 0.8;
            case "Hmmm...." -> 0.65;
            case "Risky" -> 0.5;
            case "Playing with fire" -> 0.35;
            case "Rather detrimental" -> 0.2;
            case "Suicide mission" -> 0.1;
            case "Impossible" -> 0.01;
            default -> 0.5;
        };
    }
}
