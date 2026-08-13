package com.peris.prepaco.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuration des règles CORS pour autoriser les requêtes cross-origin depuis les applications web et mobiles.
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Autoriser toutes les origines de dev/prod (localhost, web, mobile, etc.)
        configuration.setAllowedOriginPatterns(List.of("*"));

        // Autoriser toutes les méthodes HTTP courantes (y compris les requêtes preflight OPTIONS)
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"));

        // Autoriser tous les en-têtes envoyés par le client
        configuration.setAllowedHeaders(List.of("*"));

        // En-têtes exposés au client Angular/mobile
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Total-Count", "Content-Disposition"));

        // Permettre le partage des identifiants (cookies, headers d'auth)
        configuration.setAllowCredentials(true);

        // Durée en secondes de mise en cache de la réponse preflight par le navigateur
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
