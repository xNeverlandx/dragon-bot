package com.mugloar.dragon_bot.client;

import com.mugloar.dragon_bot.exception.MugloarApiException;
import com.mugloar.dragon_bot.model.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MugloarApiClient {

    private static final Logger log = LoggerFactory.getLogger(MugloarApiClient.class);
    private static final int MAX_RETRIES = 2;
    private static final Duration RETRY_DELAY = Duration.ofSeconds(1);

    private final WebClient client;

    public GameState startGame() {
        log.info("Starting new game via Mugloar API");
        return client.post()
                .uri("/game/start")
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp ->
                        resp.bodyToMono(String.class)
                                .map(body -> new MugloarApiException(resp.statusCode().value(), body)))
                .bodyToMono(GameState.class)
                .retryWhen(Retry.backoff(MAX_RETRIES, RETRY_DELAY))
                .block();
    }

    public List<Ad> getAds(String gameId) {
        log.debug("Fetching ads for game {}", gameId);
        return client.get()
                .uri("/{id}/messages", gameId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp ->
                        resp.bodyToMono(String.class)
                                .map(body -> new MugloarApiException(resp.statusCode().value(), body)))
                .bodyToFlux(Ad.class)
                .collectList()
                .retryWhen(Retry.backoff(MAX_RETRIES, RETRY_DELAY)
                        .filter(ex -> !(ex instanceof MugloarApiException mex && mex.getStatusCode() == 429)))
                .block();
    }

    public SolveResponse solve(String gameId, String adId) {
        log.debug("Solving mission {} for game {}", adId, gameId);
        return client.post()
                .uri("/{g}/solve/{a}", gameId, adId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp ->
                        resp.bodyToMono(String.class)
                                .map(body -> new MugloarApiException(resp.statusCode().value(), body)))
                .bodyToMono(SolveResponse.class)
                .retryWhen(Retry.backoff(MAX_RETRIES, RETRY_DELAY))
                .block();
    }

    public List<ShopItem> getShop(String gameId) {
        log.debug("Fetching shop for game {}", gameId);
        return client.get()
                .uri("/{id}/shop", gameId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp ->
                        resp.bodyToMono(String.class)
                                .map(body -> new MugloarApiException(resp.statusCode().value(), body)))
                .bodyToFlux(ShopItem.class)
                .collectList()
                .retryWhen(Retry.backoff(MAX_RETRIES, RETRY_DELAY)
                        .filter(ex -> !(ex instanceof MugloarApiException mex && mex.getStatusCode() == 429)))
                .block();
    }

    public PurchaseResponse buy(String gameId, String itemId) {
        log.info("Buying item {} for game {}", itemId, gameId);
        return client.post()
                .uri("/{g}/shop/buy/{i}", gameId, itemId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp ->
                        resp.bodyToMono(String.class)
                                .map(body -> new MugloarApiException(resp.statusCode().value(), body)))
                .bodyToMono(PurchaseResponse.class)
                .retryWhen(Retry.backoff(MAX_RETRIES, RETRY_DELAY))
                .block();
    }
}
