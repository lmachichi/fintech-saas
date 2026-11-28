
package com.appsaaas.fintech.common.config;

// Configuration Spring
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Configuration HTTP
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

// Méthodes HTTP
import org.springframework.http.HttpMethod;

// Gestion des sessions
import org.springframework.security.config.http.SessionCreationPolicy;

// Chaîne de filtres
import org.springframework.security.web.SecurityFilterChain;

// Sécurité par rôles
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

// Configuration CORS
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        // Activation de CORS
        http.cors(Customizer.withDefaults());

        // Règles d'accès aux endpoints
        http.authorizeHttpRequests(authorize -> authorize

                // Swagger public
                .requestMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**"
                ).permitAll()

                // Connexion publique
                .requestMatchers("/api/auth/login").permitAll()

                // Création d'un tenant publique
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/tenants"
                ).permitAll()

                // Route d'erreur publique
                .requestMatchers("/error").permitAll()

                // Toutes les autres routes nécessitent une authentification
                .anyRequest().authenticated()
        );

        // Application sans session HTTP
        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

        // Désactivation CSRF pour l'API Bearer JWT
        http.csrf(csrf -> csrf.disable());

        // Configuration de l'authentification JWT
        http.oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                        .jwtAuthenticationConverter(
                                new com.appsaaas.fintech.common.config.JwtAuthenticationConverter()
                        )
                )
        );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Origines autorisées
        configuration.setAllowedOrigins(List.of(
                "http://192.168.137.1:5500",
                "https://192.168.15.5:5500",
                "http://127.0.0.1:5500",
                "http://172.22.96.1:5500",
                "http://localhost:5500",
                "http://192.168.15.5:5500",
                "http://192.168.15.1:5500",
                "http://souhaile.runasp.net",
                "https://souhaile.runasp.net"
        ));

        // Méthodes HTTP autorisées
        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",  // IMPORTANT : nécessaire pour activer/désactiver
                "DELETE",
                "OPTIONS"
        ));

        // En-têtes autorisés
        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        // Pas de cookies cross-origin
        configuration.setAllowCredentials(false);

        // Application à toutes les routes
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
