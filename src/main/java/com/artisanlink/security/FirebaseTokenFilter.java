package com.artisanlink.security;

import com.artisanlink.common.enums.Role;
import com.artisanlink.user.model.User;
import com.artisanlink.user.repository.UserRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class FirebaseTokenFilter extends OncePerRequestFilter {

    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;

    public FirebaseTokenFilter(UserDetailsService userDetailsService, UserRepository userRepository) {
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(token);
                String firebaseUid = decodedToken.getUid();
                String email = decodedToken.getEmail();

                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Chercher l'utilisateur par firebase_uid ou email
                    User user = userRepository.findByFirebaseUid(firebaseUid)
                            .orElse(userRepository.findByEmail(email).orElse(null));

                    if (user == null) {
                        // Auto-créer l'utilisateur si il n'existe pas
                        user = createUserFromFirebaseToken(decodedToken);
                    } else {
                        // Mettre à jour le firebase_uid si nécessaire
                        if (user.getFirebaseUid() == null || user.getFirebaseUid().isEmpty()) {
                            user.setFirebaseUid(firebaseUid);
                            userRepository.save(user);
                        }
                    }

                    // Charger les détails de l'utilisateur et créer l'authentification
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (FirebaseAuthException e) {
                // Token invalide ou erreur de vérification
                logger.error("Firebase token verification failed: " + e.getMessage());
            } catch (Exception e) {
                logger.error("Error processing Firebase token: " + e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    private User createUserFromFirebaseToken(FirebaseToken decodedToken) {
        String firebaseUid = decodedToken.getUid();
        String email = decodedToken.getEmail();
        String name = decodedToken.getName();
        
        String firstName = "User";
        String lastName = "Name";
        
        // Extraire firstName et lastName du nom Firebase si disponible
        if (name != null && !name.isEmpty()) {
            String[] nameParts = name.split(" ", 2);
            firstName = nameParts[0];
            lastName = nameParts.length > 1 ? nameParts[1] : "";
        }

        // Récupérer le téléphone depuis les claims Firebase si disponible
        String phone = decodedToken.getClaims().get("phone_number") != null 
                ? decodedToken.getClaims().get("phone_number").toString() 
                : "";

        User user = User.builder()
                .firebaseUid(firebaseUid)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phone(phone)
                .role(Role.CLIENT)
                .build();

        return userRepository.save(user);
    }
}
