package com.artisanlink.auth.service;

import com.artisanlink.auth.dto.AuthResponse;
import com.artisanlink.auth.dto.GoogleRegisterRequest;
import com.artisanlink.auth.dto.LoginRequest;
import com.artisanlink.auth.dto.MeResponse;
import com.artisanlink.auth.dto.RegisterRequest;
import com.artisanlink.auth.dto.UserProfileResponse;
import com.artisanlink.common.enums.Role;
import com.artisanlink.exception.EmailAlreadyExistsException;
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
    public MeResponse verifyFirebaseTokenAndCreateUser(String firebaseToken) throws FirebaseAuthException {
        // Validation basique du format
        if (firebaseToken == null || firebaseToken.trim().isEmpty()) {
            throw new IllegalArgumentException("Le token Firebase ne peut pas être vide");
        }
        
        // Vérifier le token Firebase
        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(firebaseToken);
        String firebaseUid = decodedToken.getUid();
        String email = decodedToken.getEmail();
        
        if (email == null) {
            throw new RuntimeException("L'email est requis dans le token Firebase");
        }

        // Chercher l'utilisateur par firebase_uid ou email
        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElse(userRepository.findByEmail(email).orElse(null));

        if (user == null) {
            // Créer un nouvel utilisateur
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

            user = User.builder()
                    .firebaseUid(firebaseUid)
                    .firstName(firstName)
                    .lastName(lastName)
                    .email(email)
                    .phone(phone)
                    .role(Role.CLIENT)
                    .build();
            
            user = userRepository.save(user);
        } else {
            // Mettre à jour le firebase_uid si l'utilisateur existe mais n'a pas de firebase_uid
            if (user.getFirebaseUid() == null || user.getFirebaseUid().isEmpty()) {
                user.setFirebaseUid(firebaseUid);
                user = userRepository.save(user);
            }
        }

        // Construire la réponse
        UserProfileResponse userProfile = UserProfileResponse.builder()
                .id(user.getId())
                .firebaseUid(user.getFirebaseUid())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .build();

        return MeResponse.builder()
                .user(userProfile)
                .message("Utilisateur authentifié avec succès")
                .build();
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

        return UserProfileResponse.builder()
                .id(user.getId())
                .firebaseUid(user.getFirebaseUid())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .build();
    }

    /**
     * Enregistre un nouvel utilisateur avec email/password
     * Le frontend doit d'abord créer le compte Firebase, puis appeler cette méthode avec le token Firebase
     * 
     * @param request Les informations d'enregistrement (firstName, lastName, email, phone, password)
     * @param firebaseToken Le token Firebase ID Token obtenu après création du compte Firebase
     * @return AuthResponse avec les informations de l'utilisateur et le token Firebase
     * @throws FirebaseAuthException Si le token est invalide
     */
    @Transactional
    public AuthResponse register(RegisterRequest request, String firebaseToken) throws FirebaseAuthException {
        // Vérifier que l'email n'existe pas déjà dans notre base
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Cet email est déjà utilisé");
        }

        // Vérifier le token Firebase
        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(firebaseToken);
        String firebaseUid = decodedToken.getUid();
        String email = decodedToken.getEmail();

        // Vérifier que l'email du token correspond à l'email de la requête
        if (email == null || !email.equalsIgnoreCase(request.getEmail())) {
            throw new RuntimeException("L'email du token Firebase ne correspond pas à l'email fourni");
        }

        // Créer l'utilisateur avec les informations fournies
        User user = User.builder()
                .firebaseUid(firebaseUid)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(Role.CLIENT)
                .build();

        user = userRepository.save(user);

        // Construire la réponse
        UserProfileResponse userProfile = UserProfileResponse.builder()
                .id(user.getId())
                .firebaseUid(user.getFirebaseUid())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .build();

        return AuthResponse.builder()
                .user(userProfile)
                .message("Inscription réussie")
                .firebaseToken(firebaseToken)
                .build();
    }

    /**
     * Connecte un utilisateur avec email/password
     * Le frontend doit d'abord se connecter à Firebase, puis appeler cette méthode avec le token Firebase
     * 
     * @param request Les informations de connexion (email, password)
     * @param firebaseToken Le token Firebase ID Token obtenu après connexion Firebase
     * @return AuthResponse avec les informations de l'utilisateur et le token Firebase
     * @throws FirebaseAuthException Si le token est invalide
     */
    @Transactional
    public AuthResponse login(LoginRequest request, String firebaseToken) throws FirebaseAuthException {
        // Vérifier le token Firebase
        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(firebaseToken);
        String firebaseUid = decodedToken.getUid();
        String email = decodedToken.getEmail();

        // Vérifier que l'email du token correspond à l'email de la requête
        if (email == null || !email.equalsIgnoreCase(request.getEmail())) {
            throw new RuntimeException("L'email du token Firebase ne correspond pas à l'email fourni");
        }

        // Chercher l'utilisateur par firebase_uid ou email
        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElse(userRepository.findByEmail(email).orElse(null));

        if (user == null) {
            // Si l'utilisateur n'existe pas, le créer avec les valeurs par défaut
            String name = decodedToken.getName();
            String firstName = "User";
            String lastName = "Name";
            
            if (name != null && !name.isEmpty()) {
                String[] nameParts = name.split(" ", 2);
                firstName = nameParts[0];
                lastName = nameParts.length > 1 ? nameParts[1] : "";
            }

            String phone = decodedToken.getClaims().get("phone_number") != null 
                    ? decodedToken.getClaims().get("phone_number").toString() 
                    : "";

            user = User.builder()
                    .firebaseUid(firebaseUid)
                    .firstName(firstName)
                    .lastName(lastName)
                    .email(email)
                    .phone(phone)
                    .role(Role.CLIENT)
                    .build();
            
            user = userRepository.save(user);
        } else {
            // Mettre à jour le firebase_uid si nécessaire
            if (user.getFirebaseUid() == null || user.getFirebaseUid().isEmpty()) {
                user.setFirebaseUid(firebaseUid);
                user = userRepository.save(user);
            }
        }

        // Construire la réponse
        UserProfileResponse userProfile = UserProfileResponse.builder()
                .id(user.getId())
                .firebaseUid(user.getFirebaseUid())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .build();

        return AuthResponse.builder()
                .user(userProfile)
                .message("Connexion réussie")
                .firebaseToken(firebaseToken)
                .build();
    }

    /**
     * Enregistre ou connecte un utilisateur avec Google
     * Le frontend doit d'abord se connecter avec Google via Firebase, puis appeler cette méthode
     * 
     * @param request Les informations d'enregistrement Google (firebaseToken, firstName, lastName, phone)
     * @return AuthResponse avec les informations de l'utilisateur et le token Firebase
     * @throws FirebaseAuthException Si le token est invalide
     */
    @Transactional
    public AuthResponse registerWithGoogle(GoogleRegisterRequest request) throws FirebaseAuthException {
        // Vérifier le token Firebase
        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(request.getFirebaseToken());
        String firebaseUid = decodedToken.getUid();
        String email = decodedToken.getEmail();

        if (email == null) {
            throw new RuntimeException("L'email est requis dans le token Firebase");
        }

        // Chercher l'utilisateur par firebase_uid ou email
        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElse(userRepository.findByEmail(email).orElse(null));

        if (user == null) {
            // Créer un nouvel utilisateur avec les informations fournies
            user = User.builder()
                    .firebaseUid(firebaseUid)
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .email(email)
                    .phone(request.getPhone())
                    .role(Role.CLIENT)
                    .build();
            
            user = userRepository.save(user);
        } else {
            // Mettre à jour les informations si l'utilisateur existe déjà
            user.setFirebaseUid(firebaseUid);
            // Optionnel : mettre à jour firstName, lastName, phone si fournis
            if (request.getFirstName() != null && !request.getFirstName().isEmpty()) {
                user.setFirstName(request.getFirstName());
            }
            if (request.getLastName() != null && !request.getLastName().isEmpty()) {
                user.setLastName(request.getLastName());
            }
            if (request.getPhone() != null && !request.getPhone().isEmpty()) {
                user.setPhone(request.getPhone());
            }
            user = userRepository.save(user);
        }

        // Construire la réponse
        UserProfileResponse userProfile = UserProfileResponse.builder()
                .id(user.getId())
                .firebaseUid(user.getFirebaseUid())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .build();

        return AuthResponse.builder()
                .user(userProfile)
                .message("Authentification Google réussie")
                .firebaseToken(request.getFirebaseToken())
                .build();
    }
}
