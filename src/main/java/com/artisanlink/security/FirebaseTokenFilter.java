package com.artisanlink.security;

import com.artisanlink.auth.service.AuthService;
import com.artisanlink.user.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre de sécurité pour vérifier les tokens Firebase
 * 
 * Ce filtre intercepte toutes les requêtes et vérifie la présence d'un token
 * Firebase
 * dans le header Authorization. Si le token est valide, l'utilisateur est
 * authentifié
 * dans le contexte Spring Security.
 * 
 * Règles de sécurité Sprint 2:
 * - Les requêtes GET sur /services/** et /artisans/** sont publiques (pas de
 * vérification)
 * - Les requêtes POST/PUT/DELETE nécessitent un token Firebase valide
 * - L'endpoint POST /api/auth/me est public (authentification initiale)
 * 
 * Optimisation: Les endpoints publics GET sont ignorés pour améliorer les
 * performances
 * en évitant le traitement inutile du token.
 */
@Component
public class FirebaseTokenFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseTokenFilter.class);

    private final AuthService authService;

    public FirebaseTokenFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();
        String method = request.getMethod();

        // Optimisation: Ignorer le traitement pour les endpoints publics GET
        // Cela améliore les performances en évitant le traitement inutile du token
        if (isPublicEndpoint(method, requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Pour les endpoints protégés, vérifier la présence et la validité du token
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(token);
                String email = decodedToken.getEmail();

                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Déléguer la récupération/création de l'utilisateur au service
                    User user = authService.getOrCreateUser(decodedToken);

                    // Créer l'authentification
                    // Note: User implémente UserDetails, donc on peut l'utiliser directement
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            user, null, user.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    logger.debug("User authenticated successfully: {}", email);
                }
            } catch (FirebaseAuthException e) {
                // Token invalide ou erreur de vérification
                // Ne pas bloquer ici, laisser Spring Security gérer l'erreur d'authentification
                logger.warn("Firebase token verification failed for {} {}: {}", method, requestPath, e.getMessage());
            } catch (Exception e) {
                logger.error("Error processing Firebase token for {} {}: {}", method, requestPath, e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Vérifie si l'endpoint est public (ne nécessite pas de vérification de token)
     * 
     * Endpoints publics:
     * - GET /services/** (consultation des services)
     * - GET /artisans/** (consultation des profils artisans)
     * - POST /api/auth/me (authentification/inscription initiale)
     * - Documentation Swagger
     * 
     * @param method Méthode HTTP (GET, POST, etc.)
     * @param path   Chemin de la requête
     * @return true si l'endpoint est public, false sinon
     */
    private boolean isPublicEndpoint(String method, String path) {
        // GET sur services et artisans sont publics
        if ("GET".equals(method)) {
            // Utiliser startsWith au lieu de contains pour éviter de matcher
            // /api/artisan/services
            if (path.startsWith("/api/services") || path.startsWith("/api/artisans")) {
                return true;
            }
        }

        // POST /api/auth/me est public (authentification initiale)
        if ("POST".equals(method) && "/api/auth/me".equals(path)) {
            return true;
        }

        // Documentation Swagger est publique
        if (path.startsWith("/v3/api-docs") || path.startsWith("/swagger-ui")) {
            return true;
        }

        return false;
    }
}
