package com.mugloar.dragon_bot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${mugloar.api.base-url}") String baseUrl;

    @Bean
    public WebClient client() {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}
