package com.mugloar.dragon_bot.service;

import com.mugloar.dragon_bot.model.Ad;
import com.mugloar.dragon_bot.utils.ProbabilityMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MissionFilterService {

    private static final Logger log = LoggerFactory.getLogger(MissionFilterService.class);

    private final ProbabilityMapper mapper;


    public Optional<Ad> chooseBest(List<Ad> ads, int gold) {
        if (ads.isEmpty()) {
            log.warn("No ads available");
            return Optional.empty();
        }

        Optional<Ad> best = ads.stream()
                .filter(ad -> calculateScore(ad, gold) > 0)
                .max(Comparator.comparingDouble(ad -> calculateScore(ad, gold)));

        if (best.isEmpty()) {
            best = ads.stream()
                    .max(Comparator.comparingDouble(ad -> mapper.getProbabilityValue(ad.getProbability())));
            best.ifPresent(ad -> log.info(
                    "All missions scored poorly — falling back to safest: {} (prob={})",
                    ad.getAdId(), ad.getProbability()));
        } else {
            best.ifPresent(ad -> log.debug("Best mission: {} (reward={}, prob={})",
                    ad.getAdId(), ad.getReward(), ad.getProbability()));
        }

        return best;
    }

    private double calculateScore(Ad ad, int gold) {

        double probability = mapper.getProbabilityValue(ad.getProbability());

        if (gold < 200 && probability < 0.6) {
            return -1;
        }

        if (gold < 500 && probability < 0.3) {
            return -1;
        }

        if (gold >= 500 && probability < 0.1) {
            return -1;
        }

        double value = ad.getReward() * probability;

        double urgencyBonus = Math.max(0, (3 - ad.getExpiresIn())) * 10;

        return value + urgencyBonus;
    }
}
