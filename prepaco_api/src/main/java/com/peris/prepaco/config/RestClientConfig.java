package com.peris.prepaco.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configuration du {@link RestClient} (remplace {@code RestTemplate}).
 * Disponible depuis Spring 6 / Spring Boot 3+.
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .build();
    }
}
