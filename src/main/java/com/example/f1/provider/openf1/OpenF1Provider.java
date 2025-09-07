package com.example.f1.provider.openf1;

import com.example.f1.provider.F1Provider;
import com.example.f1.provider.dto.ExternalDriver;
import com.example.f1.provider.dto.ExternalSession;
import com.example.f1.provider.dto.Filters;
import io.netty.handler.logging.LogLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.transport.logging.AdvancedByteBufFormat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class OpenF1Provider implements F1Provider {

    private final WebClient openF1WebClient;

    @Override
    public List<ExternalSession> listSessions(Map<Filters, String> filters) {
        Map<String, String> f1ProviderFilterNames = filters.entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(e ->
                    switch (e.getKey()) {
                        case SESSION_TYPE -> "session_type";
                        case YEAR -> "year";
                        case COUNTRY -> "country_name";
                }, Map.Entry::getValue));
        WebClient.RequestHeadersUriSpec<?> req = openF1WebClient.get();
        WebClient.RequestHeadersSpec<?> spec = req.uri(uriBuilder -> {
            var b = uriBuilder.path("/v1/sessions");
            for (var e : f1ProviderFilterNames.entrySet()) b = b.queryParam(e.getKey(), e.getValue());
            return b.build();
        });
        var start = Instant.now();
        return spec.accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToFlux(Map.class)
                .doOnSubscribe(s -> log.info("openf1.sessions request filters={}", filters))
                .doOnNext(it -> log.debug("openf1.sessions item={}", it))
                .doOnComplete(() -> log.info("openf1.sessions ok duration={}", Duration.between(start, Instant.now())))
                .map(this::toSession)
                .collectList()
                .block();
    }

    @Override
    public List<ExternalDriver> listDriversForYear(int year) {
        var start = Instant.now();
        return openF1WebClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/drivers").queryParam("year", year).build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToFlux(Map.class)
                .doOnSubscribe(s -> log.info("openf1.drivers request year={}", year))
                .doOnNext(it -> log.debug("openf1.drivers item={}", it))
                .doOnComplete(() -> log.info("openf1.drivers ok duration={}", Duration.between(start, Instant.now())))
                .map(this::toDriver)
                .collectList()
                .block();
    }

    private ExternalSession toSession(Map m) {
        return ExternalSession.builder()
                .id(String.valueOf(m.getOrDefault("session_key", String.valueOf(m.getOrDefault("id", "")))))
                .sessionType(String.valueOf(m.getOrDefault("session_type", "")))
                .year(m.get("year") == null ? null : Integer.valueOf(String.valueOf(m.get("year"))))
                .country(String.valueOf(m.getOrDefault("country_name", m.getOrDefault("country", ""))))
                .name(String.valueOf(m.getOrDefault("session_name", m.getOrDefault("name", ""))))
                .circuit(String.valueOf(m.getOrDefault("circuit_short_name", m.getOrDefault("circuit", ""))))
                .startTime(String.valueOf(m.getOrDefault("date_start", m.getOrDefault("start_time", ""))))
                .build();
    }

    private ExternalDriver toDriver(Map m) {
        String full = (m.get("full_name") != null) ? String.valueOf(m.get("full_name"))
                : m.get("first_name") != null || m.get("last_name") != null
                    ? (m.getOrDefault("first_name", "") + " " + m.getOrDefault("last_name", "")).trim()
                    : String.valueOf(m.getOrDefault("name", ""));
        String id = String.valueOf(m.getOrDefault("driver_number", String.valueOf(m.getOrDefault("id", ""))));
        return ExternalDriver.builder().id(id).fullName(full).build();
    }

    private static ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(req -> {
            log.info("HTTP {} {} headers={}", req.method(), req.url(), mask(req.headers()));
            return Mono.just(req);
        });
    }

    private static ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(resp -> {
            log.info("HTTP {} headers={}", resp.statusCode(), resp.headers().asHttpHeaders());
            return Mono.just(resp);
        });
    }

    private static Map<String, List<String>> mask(org.springframework.http.HttpHeaders h) {
        var copy = new org.springframework.http.HttpHeaders();
        copy.putAll(h);
        if (copy.containsKey("Authorization")) copy.put("Authorization", List.of("***"));
        return copy;
    }
}
