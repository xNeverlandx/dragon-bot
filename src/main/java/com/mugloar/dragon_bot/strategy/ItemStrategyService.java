package com.mugloar.dragon_bot.strategy;

import com.mugloar.dragon_bot.model.ShopItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ItemStrategyService {

    private static final Logger log = LoggerFactory.getLogger(ItemStrategyService.class);

    private static final String HEALING_POTION_ID = "hpot";
    private static final List<String> BASIC_IDS = List.of("cs", "gas", "wax", "tricks", "wingpot");
    private static final List<String> ADVANCED_IDS = List.of("ch", "rf", "iron", "mtrix", "wingpotmax");

    private final Map<String, Integer> purchaseCounts = new HashMap<>();
    private int totalItemsBought = 0;

    public void reset() {
        purchaseCounts.clear();
        totalItemsBought = 0;
        log.info("Item strategy state reset for new game");
    }

    public String choose(List<ShopItem> shop, int gold, int lives, int bestExpires) {

        if (lives <= 2 && gold >= 50) {
            return HEALING_POTION_ID;
        }

        if (bestExpires <= 2) {
            return null;
        }

        if (totalItemsBought < 10 && gold >= 100) {
            return nextBalancedItem(shop, BASIC_IDS, gold);
        }

        if (totalItemsBought < 25 && gold >= 300) {
            return nextBalancedItem(shop, ADVANCED_IDS, gold);
        }

        if (gold > 1000 && totalItemsBought < 40) {
            return nextBalancedItem(shop, ADVANCED_IDS, gold);
        }

        return null;
    }

    public void onBuy(String itemId) {
        totalItemsBought++;
        purchaseCounts.merge(itemId, 1, Integer::sum);
    }

    private String nextBalancedItem(List<ShopItem> shop, List<String> targetOrder, int gold) {
        return shop.stream()
                .filter(item -> targetOrder.contains(item.getId()))
                .filter(item -> item.getCost() <= gold)
                .min(Comparator
                        .comparingInt((ShopItem item) -> purchaseCounts.getOrDefault(item.getId(), 0))
                        .thenComparingInt(item -> targetOrder.indexOf(item.getId())))
                .map(ShopItem::getId)
                .orElse(null);
    }
}
