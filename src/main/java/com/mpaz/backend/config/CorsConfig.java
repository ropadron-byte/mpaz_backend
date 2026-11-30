package com.mpaz.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * La app Android no necesita CORS, pero Swagger y una posible web sí. Los orígenes
 * se configuran con CORS_ORIGINS (separados por coma).
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${cors.allowed-origins:http://localhost:5173}") String origenes) {

        List<String> lista = Arrays.stream(origenes.split(","))
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .toList();

        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuracion.setExposedHeaders(List.of("Location"));
        configuracion.setMaxAge(3600L);

        if (lista.contains("*")) {
            configuracion.setAllowedOriginPatterns(List.of("*"));
            configuracion.setAllowCredentials(false);
        } else {
            configuracion.setAllowedOrigins(lista);
            configuracion.setAllowCredentials(true);
        }

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }
}
