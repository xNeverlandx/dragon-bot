package com.mugloar.dragon_bot.controller;

import com.mugloar.dragon_bot.model.GameStatus;
import com.mugloar.dragon_bot.service.BotRunnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;

@RestController
@RequestMapping("/game")
@RequiredArgsConstructor
public class GameController {

    private static final Duration HEARTBEAT_INTERVAL = Duration.ofSeconds(15);

    private final BotRunnerService bot;

    @PostMapping("/start")
    public String start() {
        bot.start();
        return "Bot started";
    }

    @PostMapping("/stop")
    public String stop() {
        bot.stop();
        return "Bot stopped";
    }

    @GetMapping("/status")
    public GameStatus status() {
        return bot.status();
    }

    @GetMapping(path = "/status/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<GameStatus>> statusStream() {
        Flux<ServerSentEvent<GameStatus>> statusEvents = bot.statusStream()
                .map(s -> ServerSentEvent.<GameStatus>builder()
                        .event("status")
                        .data(s)
                        .build());

        Flux<ServerSentEvent<GameStatus>> heartbeat = Flux.interval(HEARTBEAT_INTERVAL)
                .map(i -> ServerSentEvent.<GameStatus>builder()
                        .comment("keep-alive")
                        .build());

        return Flux.merge(statusEvents, heartbeat);
    }
}
