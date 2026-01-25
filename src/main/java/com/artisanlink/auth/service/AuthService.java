package com.artisanlink.auth.service;

import com.artisanlink.auth.dto.MeResponse;
import com.artisanlink.auth.dto.UserProfileResponse;
import com.artisanlink.auth.dto.UserSyncRequest;
import com.artisanlink.common.enums.Role;
import com.artisanlink.user.model.User;
import com.artisanlink.user.repository.UserRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Vérifie le token Firebase et crée/récupère l'utilisateur dans MySQL
     * 
     * @param firebaseToken Le token Firebase ID Token
     * @return MeResponse avec les informations de l'utilisateur
     * @throws FirebaseAuthException Si le token est invalide
     */
    @Transactional
    public MeResponse verifyFirebaseTokenAndCreateUser(String firebaseToken, UserSyncRequest syncRequest)
            throws FirebaseAuthException {
        // Validation basique du format
        if (firebaseToken == null || firebaseToken.trim().isEmpty()) {
            throw new IllegalArgumentException("Le token Firebase ne peut pas être vide");
        }

        // Vérifier le token Firebase
        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(firebaseToken);
        String email = decodedToken.getEmail();

        if (email == null) {
            throw new RuntimeException("L'email est requis dans le token Firebase");
        }

        User user = getOrCreateUser(decodedToken, syncRequest);

        // Construire la réponse
        UserProfileResponse userProfile = mapToProfileResponse(user);

        return MeResponse.builder()
                .user(userProfile)
                .message("Utilisateur authentifié avec succès")
                .build();
    }

    /**
     * Crée ou met à jour l'utilisateur à partir du token Firebase
     * 
     * @param decodedToken Le token Firebase décodé
     * @return L'utilisateur persistant
     */
    /**
     * Crée ou met à jour l'utilisateur à partir du token Firebase
     * 
     * @param decodedToken Le token Firebase décodé
     * @return L'utilisateur persistant
     */
    @Transactional
    public User getOrCreateUser(FirebaseToken decodedToken) {
        return getOrCreateUser(decodedToken, null);
    }

    /**
     * Crée ou met à jour l'utilisateur à partir du token Firebase et des données
     * fournies
     * 
     * @param decodedToken Le token Firebase décodé
     * @param syncRequest  Les données optionnelles fournies par le client
     * @return L'utilisateur persistant
     */
    @Transactional
    public User getOrCreateUser(FirebaseToken decodedToken, UserSyncRequest syncRequest) {
        String firebaseUid = decodedToken.getUid();
        String email = decodedToken.getEmail();

        // Chercher l'utilisateur par firebase_uid ou email
        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElse(userRepository.findByEmail(email).orElse(null));

        if (user == null) {
            // Créer un nouvel utilisateur
            user = createUserFromToken(decodedToken, syncRequest);
        } else {
            // Mettre à jour les informations existantes
            boolean updated = false;

            // Lier le firebase_uid si manquant
            if (user.getFirebaseUid() == null || !user.getFirebaseUid().equals(firebaseUid)) {
                user.setFirebaseUid(firebaseUid);
                updated = true;
            }

            // Mettre à jour avec les données fournies si présentes
            if (syncRequest != null) {
                if (syncRequest.getFirstName() != null && !syncRequest.getFirstName().isEmpty()
                        && !syncRequest.getFirstName().equals(user.getFirstName())) {
                    user.setFirstName(syncRequest.getFirstName());
                    updated = true;
                }
                if (syncRequest.getLastName() != null && !syncRequest.getLastName().isEmpty()
                        && !syncRequest.getLastName().equals(user.getLastName())) {
                    user.setLastName(syncRequest.getLastName());
                    updated = true;
                }
                if (syncRequest.getPhone() != null && !syncRequest.getPhone().isEmpty()
                        && !syncRequest.getPhone().equals(user.getPhone())) {
                    user.setPhone(syncRequest.getPhone());
                    updated = true;
                }
            }

            if (updated) {
                user = userRepository.save(user);
            }
        }
        return user;
    }

    /**
     * Récupère le profil de l'utilisateur actuellement authentifié
     * 
     * @return UserProfileResponse avec les informations de l'utilisateur
     */
    public UserProfileResponse getCurrentUserProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return mapToProfileResponse(user);
    }

    private User createUserFromToken(FirebaseToken decodedToken, UserSyncRequest syncRequest) {
        String firebaseUid = decodedToken.getUid();
        String email = decodedToken.getEmail();
        String name = decodedToken.getName();

        String firstName = "User";
        String lastName = "Name";

        // Priorité aux données fournies
        if (syncRequest != null) {
            if (syncRequest.getFirstName() != null && !syncRequest.getFirstName().isEmpty()) {
                firstName = syncRequest.getFirstName();
            }
            if (syncRequest.getLastName() != null && !syncRequest.getLastName().isEmpty()) {
                lastName = syncRequest.getLastName();
            }
        }

        // Sinon, extraire du token si pas déjà défini par syncRequest
        if ((firstName.equals("User") || lastName.equals("Name")) && name != null && !name.isEmpty()) {
            if (firstName.equals("User")) {
                String[] nameParts = name.split(" ", 2);
                firstName = nameParts[0];
                lastName = nameParts.length > 1 ? nameParts[1] : (lastName.equals("Name") ? "" : lastName);
            }
        }

        // Récupérer le téléphone depuis syncRequest (priorité) ou claims Firebase
        String phone = "";
        if (syncRequest != null && syncRequest.getPhone() != null && !syncRequest.getPhone().isEmpty()) {
            phone = syncRequest.getPhone();
        } else {
            phone = decodedToken.getClaims().get("phone_number") != null
                    ? decodedToken.getClaims().get("phone_number").toString()
                    : "";
        }

        User user = User.builder()
                .firebaseUid(firebaseUid)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phone(phone)
                .roles(new java.util.HashSet<>(java.util.List.of(Role.CLIENT)))
                .build();

        return userRepository.save(user);
    }

    private UserProfileResponse mapToProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .firebaseUid(user.getFirebaseUid())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .roles(user.getRoles())
                .build();
    }
}
