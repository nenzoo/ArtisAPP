package com.artisanlink.config;

import com.artisanlink.security.AuthEntryPointJwt;
import com.artisanlink.security.FirebaseTokenFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Configuration de sécurité Spring Security avec Firebase Authentication
 * 
 * Modèle de sécurité Sprint 2 + Sprint 3:
 * - Accès PUBLIC (sans authentification):
 * * GET /services/** - Consultation et recherche de services
 * * GET /artisans/** - Consultation des profils artisans
 * * POST /api/auth/me - Authentification/Inscription (endpoint d'entrée)
 * 
 * - Accès PROTÉGÉ (authentification Firebase requise):
 * * POST/PUT/DELETE /artisan/** - Gestion profil et services artisan (Sprint 3)
 * * POST /bookings - Réservations (Sprint futur)
 * * POST /messages - Chat/Messagerie (Sprint futur)
 * * POST /reviews - Avis et notes (Sprint futur)
 * * PUT /profile - Modification du profil utilisateur
 * * Tous les autres endpoints d'écriture (POST/PUT/DELETE)
 * 
 * Comportement similaire à TaskRabbit / Airbnb / Fiverr :
 * Consultation publique, authentification requise pour les actions.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final AuthEntryPointJwt unauthorizedHandler;
    private final FirebaseTokenFilter firebaseTokenFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    public SecurityConfig(
            AuthEntryPointJwt unauthorizedHandler,
            FirebaseTokenFilter firebaseTokenFilter,
            CorsConfigurationSource corsConfigurationSource) {
        this.unauthorizedHandler = unauthorizedHandler;
        this.firebaseTokenFilter = firebaseTokenFilter;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Désactiver CSRF car on utilise des tokens Firebase (API stateless)
                .csrf(csrf -> csrf.disable())

                // Configurer CORS avec la configuration globale
                .cors(cors -> cors.configurationSource(corsConfigurationSource))

                // Gérer les erreurs d'authentification
                .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorizedHandler))

                // Session stateless (pas de session HTTP, tout est géré par Firebase tokens)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Configuration des autorisations
                .authorizeHttpRequests(auth -> auth
                        // Endpoints publics - Consultation uniquement (GET)
                        .requestMatchers(HttpMethod.GET, "/api/services/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/artisans/**").permitAll()

                        // Endpoint d'authentification/inscription (POST)
                        // Doit être public pour permettre la première connexion
                        .requestMatchers(HttpMethod.POST, "/api/auth/me").permitAll()

                        // Documentation Swagger (développement uniquement)
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // Endpoints artisan protégés (Sprint 3)
                        // POST/PUT/DELETE sur /api/artisan/** nécessitent une authentification
                        .requestMatchers("/api/artisan/**").authenticated()

                        // Tous les autres endpoints nécessitent une authentification Firebase
                        // Cela inclut :
                        // - POST/PUT/DELETE sur /services/** (futur)
                        // - POST /bookings (réservations)
                        // - POST /messages (chat)
                        // - POST /reviews (avis)
                        // - PUT /profile (modification profil)
                        // - GET /api/auth/profile (profil utilisateur)
                        .anyRequest().authenticated());

        // Ajouter le filtre Firebase avant le filtre d'authentification par défaut
        http.addFilterBefore(firebaseTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
