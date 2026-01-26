package com.artisanlink.common;

import com.artisanlink.artisan.model.ArtisanProfile;
import com.artisanlink.artisan.repository.ArtisanRepository;
import com.artisanlink.common.enums.ArtisanStatus;
import com.artisanlink.common.enums.PriceType;
import com.artisanlink.common.enums.Role;
import com.artisanlink.service.model.Service;
import com.artisanlink.service.repository.ServiceRepository;
import com.artisanlink.user.model.User;
import com.artisanlink.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

        private final UserRepository userRepository;
        private final ArtisanRepository artisanRepository;
        private final ServiceRepository serviceRepository;

        @Override
        @Transactional
        public void run(String... args) throws Exception {
                System.out.println(">>> Vérification de l'initialisation des données...");
                long userCount = userRepository.count();
                long artisanCount = artisanRepository.count();
                long serviceCount = serviceRepository.count();

                System.out.println(">>> Comptes en base : Users=" + userCount + ", Artisans=" + artisanCount
                                + ", Services=" + serviceCount);

                if (serviceCount > 0) {
                        System.out.println(">>> Données déjà présentes. Fin de l'initialisation.");
                        return;
                }

                System.out.println(">>> Table des services vide. Vérification/Création des données...");
                // 1. Create Users (only if they don't exist yet)
                System.out.println(">>> Création des utilisateurs...");
                User user1 = userRepository.findByEmail("ahmed@example.com")
                                .orElseGet(() -> userRepository.save(User.builder()
                                                .firstName("Ahmed")
                                                .lastName("Artisan")
                                                .email("ahmed@example.com")
                                                .phone("0600000001")
                                                .firebaseUid("uid-artisan-1")
                                                .roles(new java.util.HashSet<>(
                                                                java.util.List.of(Role.CLIENT, Role.ARTISAN)))
                                                .build()));

                User user2 = userRepository.findByEmail("karim@example.com")
                                .orElseGet(() -> userRepository.save(User.builder()
                                                .firstName("Karim")
                                                .lastName("Bricoleur")
                                                .email("karim@example.com")
                                                .phone("0600000002")
                                                .firebaseUid("uid-artisan-2")
                                                .roles(new java.util.HashSet<>(
                                                                java.util.List.of(Role.CLIENT, Role.ARTISAN)))
                                                .build()));

                System.out.println(">>> Utilisateurs OK. Création des profils artisans...");
                // 2. Create Artisan Profiles
                ArtisanProfile profile1 = ArtisanProfile.builder()
                                .user(user1)
                                .metier("Plombier")
                                .bio("Expert en plomberie et chauffage avec 10 ans d'expérience.")
                                .city("Casablanca")
                                .experience(10)
                                .status(ArtisanStatus.APPROVED)
                                .photoUrl("https://ui-avatars.com/api/?name=Ahmed+Artisan")
                                .build();

                ArtisanProfile profile2 = ArtisanProfile.builder()
                                .user(user2)
                                .metier("Menuisier")
                                .bio("Menuisier passionné, spécialisé dans le mobilier sur mesure.")
                                .city("Rabat")
                                .experience(8)
                                .status(ArtisanStatus.APPROVED)
                                .photoUrl("https://ui-avatars.com/api/?name=Karim+Bricoleur")
                                .build();

                artisanRepository.saveAll(List.of(profile1, profile2));

                System.out.println(">>> Profils artisans OK. Création des services...");
                // 3. Create Services
                Service s1 = Service.builder()
                                .artisan(profile1)
                                .title("Réparation de fuite")
                                .description("Réparation rapide de toutes sortes de fuites d'eau.")
                                .category("Plomberie")
                                .city("Casablanca")
                                .priceType(PriceType.FIXED)
                                .priceValue(200.0)
                                .active(true)
                                .build();

                Service s2 = Service.builder()
                                .artisan(profile1)
                                .title("Installation chauffe-eau")
                                .description("Installation de chauffe-eau électrique ou gaz.")
                                .category("Plomberie")
                                .city("Casablanca")
                                .priceType(PriceType.FIXED)
                                .priceValue(500.0)
                                .active(true)
                                .build();

                Service s3 = Service.builder()
                                .artisan(profile2)
                                .title("Fabrication de table")
                                .description("Table en bois massif sur mesure.")
                                .category("Menuiserie")
                                .city("Rabat")
                                .priceType(PriceType.FIXED)
                                .priceValue(1500.0)
                                .active(true)
                                .build();

                serviceRepository.saveAll(List.of(s1, s2, s3));
                System.out.println(">>> INITIALISATION TERMINÉE AVEC SUCCÈS !");
        }
}
