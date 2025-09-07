package com.example.f1.configuration;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.nio.charset.StandardCharsets;

@Slf4j
@Configuration
public class HttpLoggingConfig {

    //TODO optimize logging of large requests/responses

    @Bean
    public Filter httpLoggingFilter() {
        return (req, res, chain) -> {
            HttpServletRequest request = (HttpServletRequest) req;
            HttpServletResponse response = (HttpServletResponse) res;

            var reqWrapper = new ContentCachingRequestWrapper(request);
            var resWrapper = new ContentCachingResponseWrapper(response);

            long start = System.currentTimeMillis();
            chain.doFilter(reqWrapper, resWrapper);
            long took = System.currentTimeMillis() - start;

            String reqBody = new String(reqWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
            String resBody = new String(resWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);

            String auth = request.getHeader("Authorization") != null ? "***" : null;

            log.info("HTTP {} {} status={} took={}ms auth={}",
                    request.getMethod(), request.getRequestURI(), resWrapper.getStatus(), took, auth);
            if (!reqBody.isBlank()) log.debug("REQ body: {}", reqBody);
            if (!resBody.isBlank()) log.debug("RES body: {}", resBody);

            resWrapper.copyBodyToResponse();
        };
    }
}
