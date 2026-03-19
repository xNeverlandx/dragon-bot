package com.mugloar.dragon_bot;

import com.mugloar.dragon_bot.model.ShopItem;
import com.mugloar.dragon_bot.strategy.ItemStrategyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ItemStrategyServiceTest {

    private ItemStrategyService strategy;

    @BeforeEach
    void setup() {
        strategy = new ItemStrategyService();
    }

    @Test
    void shouldBuyHealingPotionWhenLowLives() {
        String result = strategy.choose(shop(), 100, 2, 5);

        assertThat(result).isEqualTo("hpot");
    }

    @Test
    void shouldNotBuyWhenMissionExpiresSoon() {
        String result = strategy.choose(shop(), 500, 5, 2);

        assertThat(result).isNull();
    }

    @Test
    void shouldBuyBasicItemWhenUnder10Items() {
        String result = strategy.choose(shop(), 150, 5, 5);

        assertThat(result).isIn("cs", "gas", "wax", "tricks", "wingpot");
    }

    @Test
    void shouldBuyAdvancedItemAfter10Items() {
        for (int i = 0; i < 10; i++) {
            strategy.onBuy("cs");
        }

        String result = strategy.choose(shop(), 500, 5, 5);

        assertThat(result).isIn("ch", "rf", "iron", "mtrix", "wingpotmax");
    }

    @Test
    void shouldBalanceItemsInsteadOfSpammingSame() {
        String first = strategy.choose(shop(), 150, 5, 5);
        strategy.onBuy(first);

        String second = strategy.choose(shop(), 150, 5, 5);

        assertThat(second).isNotEqualTo(first);
    }

    @Test
    void shouldRespectGoldLimit() {
        String result = strategy.choose(shop(), 50, 5, 5);

        assertThat(result).isNull();
    }

    @Test
    void shouldBuyAdvancedWhenRich() {
        for (int i = 0; i < 25; i++) {
            strategy.onBuy("cs");
        }

        String result = strategy.choose(shop(), 1500, 5, 5);

        assertThat(result).isIn("ch", "rf", "iron", "mtrix", "wingpotmax");
    }

    @Test
    void shouldStopBuyingAfterLimit() {
        for (int i = 0; i < 40; i++) {
            strategy.onBuy("cs");
        }

        String result = strategy.choose(shop(), 2000, 5, 5);

        assertThat(result).isNull();
    }

    private List<ShopItem> shop() {
        return List.of(
                item("hpot", 50),
                item("cs", 100),
                item("gas", 100),
                item("wax", 100),
                item("tricks", 100),
                item("wingpot", 100),
                item("ch", 300),
                item("rf", 300),
                item("iron", 300),
                item("mtrix", 300),
                item("wingpotmax", 300)
        );
    }

    private ShopItem item(String id, int cost) {
        ShopItem item = new ShopItem();
        item.setId(id);
        item.setCost(cost);
        return item;
    }
}
