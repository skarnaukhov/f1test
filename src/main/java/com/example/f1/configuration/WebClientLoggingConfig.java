package com.example.f1.configuration;

import io.netty.handler.logging.LogLevel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.transport.logging.AdvancedByteBufFormat;

import java.util.List;

@Slf4j
@Configuration
public class WebClientLoggingConfig {

    //TODO optimize logging of large requests/responses

    @Bean
    WebClient openF1WebClient(@Value("${provider.openf1.base-url}") String baseUrl) {
        HttpClient http = HttpClient.create()
                .wiretap("reactor.netty.http.client.HttpClient", LogLevel.DEBUG, AdvancedByteBufFormat.TEXTUAL);

        return WebClient.builder()
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(http))
                .filter(ExchangeFilterFunction.ofRequestProcessor(req -> {
                    String auth = req.headers().getFirst("Authorization") != null ? "***" : null;
                    log.info("→ {} {} auth={}", req.method(), req.url(), auth);
                    return Mono.just(req);
                }))
                .filter(ExchangeFilterFunction.ofResponseProcessor(resp -> {
                    log.info("← {} headers={}", resp.statusCode(), resp.headers().asHttpHeaders());
                    return Mono.just(resp);
                }))
                .build();
    }

    static java.util.Map<String, List<String>> mask(org.springframework.http.HttpHeaders h) {
        var copy = new org.springframework.http.HttpHeaders();
        copy.putAll(h);
        if (copy.containsKey("Authorization")) copy.put("Authorization", List.of("***"));
        return copy;
    }
}

