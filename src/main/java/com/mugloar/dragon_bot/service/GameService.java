package com.mugloar.dragon_bot.service;

import com.mugloar.dragon_bot.client.MugloarApiClient;
import com.mugloar.dragon_bot.model.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameService {

    private static final Logger log = LoggerFactory.getLogger(GameService.class);

    private final MugloarApiClient api;
    private final EncryptionService encryptionService;

    public GameState start() {
        log.info("Requesting new game from API");
        return api.startGame();
    }

    public List<Ad> ads(String gameId) {
        List<Ad> ads = api.getAds(gameId).stream()
                .map(encryptionService::decrypt)
                .toList();
        log.debug("Fetched {} ads for game {}", ads.size(), gameId);
        return ads;
    }

    public SolveResponse solve(String gameId, String adId) {
        log.debug("Solving ad {} for game {}", adId, gameId);
        return api.solve(gameId, adId);
    }

    public List<ShopItem> shop(String gameId) {
        return api.getShop(gameId);
    }

    public PurchaseResponse buy(String gameId, String itemId) {
        log.debug("Purchasing item {} for game {}", itemId, gameId);
        return api.buy(gameId, itemId);
    }
}
