package com.mugloar.dragon_bot.service;

import com.mugloar.dragon_bot.model.*;
import com.mugloar.dragon_bot.strategy.ItemStrategyService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BotRunnerService {

    private static final Logger log = LoggerFactory.getLogger(BotRunnerService.class);

    private final GameService service;
    private final MissionFilterService filter;
    private final ItemStrategyService itemStrategyService;

    private volatile boolean running = false;
    private volatile GameStatus status = new GameStatus();

    private final Sinks.Many<GameStatus> statusSink =
            Sinks.many().replay().latest();

    public Flux<GameStatus> statusStream() {
        return statusSink.asFlux()
                .startWith(this.status);
    }

    private void publishStatus(GameStatus newStatus) {
        this.status = newStatus;
        statusSink.tryEmitNext(newStatus);
    }

    public void start() {
        if (running) {
            throw new IllegalStateException("Game is already running");
        }
        running = true;
        new Thread(this::loop, "bot-game-loop").start();
    }

    public void stop() {
        log.info("Stop requested");
        running = false;
    }

    public GameStatus status() {
        return status;
    }

    private void loop() {
        try {
            itemStrategyService.reset();

            GameState game = service.start();
            log.info("New game started — gameId={}", game.getGameId());

            publishStatus(new GameStatus(
                    game.getGameId(),
                    game.getScore(),
                    game.getGold(),
                    game.getLives(),
                    0,
                    "",
                    true
            ));

            while (running && status.getLives() > 0) {
                try {
                    playTurn();
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    log.error("Error during turn {}: {}", status.getTurn(), e.getMessage(), e);
                    Thread.sleep(3000);
                }
            }

            log.info("Game over — Score: {}, Turns: {}", status.getScore(), status.getTurn());
        } catch (Exception e) {
            log.error("Fatal error in game loop: {}", e.getMessage(), e);
        } finally {
            running = false;
            GameStatus current = status;
            publishStatus(new GameStatus(
                    current.getGameId(),
                    current.getScore(),
                    current.getGold(),
                    current.getLives(),
                    current.getTurn(),
                    current.getLastMission(),
                    false
            ));
        }
    }

    private void playTurn() {
        GameStatus current = status;

        List<Ad> ads = service.ads(current.getGameId());

        Optional<Ad> best = filter.chooseBest(ads, current.getGold());

        List<ShopItem> shop = service.shop(current.getGameId());

        String item = itemStrategyService.choose(
                shop,
                current.getGold(),
                current.getLives(),
                best.map(Ad::getExpiresIn).orElse(Integer.MAX_VALUE)
        );

        if (item != null) {
            log.debug("Buying item: {}", item);
            PurchaseResponse purchase = service.buy(current.getGameId(), item);

            Optional<ShopItem> shopItem = shop.stream()
                    .filter(s -> item.equals(s.getId()))
                    .findFirst();
            String itemName = shopItem.map(ShopItem::getName).orElse(item);
            int itemCost = shopItem.map(ShopItem::getCost).orElse(0);

            if (purchase.isShoppingSuccess()) {
                publishStatus(new GameStatus(
                        current.getGameId(),
                        current.getScore(),
                        purchase.getGold(),
                        purchase.getLives(),
                        purchase.getTurn(),
                        current.getLastMission(),
                        true,
                        "purchase_success",
                        String.format("Bought %s (%d gold)", itemName, itemCost)
                ));
                itemStrategyService.onBuy(item);
            } else {
                publishStatus(new GameStatus(
                        current.getGameId(),
                        current.getScore(),
                        purchase.getGold(),
                        purchase.getLives(),
                        purchase.getTurn(),
                        current.getLastMission(),
                        true,
                        "purchase_fail",
                        String.format("Failed to buy %s (%d gold)", itemName, itemCost)
                ));
            }
            return;
        }

        if (best.isEmpty()) {
            log.warn("No suitable mission and nothing to buy — skipping turn");
            publishStatus(new GameStatus(
                    current.getGameId(),
                    current.getScore(),
                    current.getGold(),
                    current.getLives(),
                    current.getTurn(),
                    current.getLastMission(),
                    true,
                    "skip",
                    "No suitable mission and nothing to buy"
            ));
            return;
        }

        Ad mission = best.get();
        log.debug("Solving mission: {} (reward={}, prob={})",
                mission.getAdId(), mission.getReward(), mission.getProbability());

        SolveResponse result = service.solve(current.getGameId(), mission.getAdId());

        String action = result.isSuccess() ? "mission_success" : "mission_fail";
        String detail = result.isSuccess()
                ? String.format("Mission succeeded: %s (+%d gold)", mission.getMessage(), mission.getReward())
                : String.format("Mission failed: %s", mission.getMessage());

        publishStatus(new GameStatus(
                current.getGameId(),
                result.getScore(),
                result.getGold(),
                result.getLives(),
                current.getTurn() + 1,
                mission.getMessage(),
                true,
                action,
                detail
        ));

        log.debug("Turn {} — Lives: {}, Score: {}, Gold: {}",
                status.getTurn(), status.getLives(), status.getScore(), status.getGold());
    }
}
