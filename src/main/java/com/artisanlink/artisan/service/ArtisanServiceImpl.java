package com.artisanlink.artisan.service;

import com.artisanlink.artisan.dto.ArtisanProfileDTO;
import com.artisanlink.artisan.dto.CreateArtisanProfileRequest;
import com.artisanlink.artisan.dto.UpdateArtisanProfileRequest;
import com.artisanlink.artisan.model.ArtisanProfile;
import com.artisanlink.artisan.repository.ArtisanRepository;
import com.artisanlink.common.enums.ArtisanStatus;
import com.artisanlink.common.enums.Role;
import com.artisanlink.exception.ResourceNotFoundException;
import com.artisanlink.service.dto.ServiceSummaryDTO;
import com.artisanlink.user.model.User;
import com.artisanlink.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArtisanServiceImpl implements ArtisanService {

        private final ArtisanRepository artisanRepository;
        private final UserRepository userRepository;

        @Override
        @Transactional
        public ArtisanProfileDTO createArtisanProfile(String email, CreateArtisanProfileRequest request) {
                log.info("Création d'un profil artisan pour l'utilisateur: {}", email);
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

                if (artisanRepository.findByUser(user).isPresent()) {
                        throw new IllegalStateException("Un profil artisan existe déjà pour cet utilisateur");
                }

                ArtisanProfile profile = ArtisanProfile.builder()
                                .metier(request.getMetier())
                                .city(request.getCity())
                                .bio(request.getBio())
                                .experience(request.getExperience())
                                .photoUrl(request.getPhotoUrl())
                                .user(user)
                                .status(ArtisanStatus.PENDING)
                                .build();

                // Ajouter le rôle ARTISAN à l'utilisateur
                user.getRoles().add(Role.ARTISAN);
                userRepository.save(user);

                return mapToDTO(artisanRepository.save(profile));
        }

        @Override
        @Transactional(readOnly = true)
        public ArtisanProfileDTO getArtisanProfile(Long id) {
                ArtisanProfile profile = artisanRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Profil artisan", id));
                return mapToDTO(profile);
        }

        @Override
        @Transactional(readOnly = true)
        public ArtisanProfileDTO getMyArtisanProfile(String email) {
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

                ArtisanProfile profile = artisanRepository.findByUser(user)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Profil artisan non trouvé pour cet utilisateur"));

                return mapToDTO(profile);
        }

        @Override
        @Transactional
        public ArtisanProfileDTO updateArtisanProfile(String email, UpdateArtisanProfileRequest request) {
                log.info("Mise à jour du profil artisan pour l'utilisateur: {}", email);
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

                ArtisanProfile profile = artisanRepository.findByUser(user)
                                .orElseThrow(() -> new ResourceNotFoundException("Profil artisan non trouvé"));

                if (request.getMetier() != null)
                        profile.setMetier(request.getMetier());
                if (request.getCity() != null)
                        profile.setCity(request.getCity());
                if (request.getBio() != null)
                        profile.setBio(request.getBio());
                if (request.getExperience() != null)
                        profile.setExperience(request.getExperience());
                if (request.getPhotoUrl() != null)
                        profile.setPhotoUrl(request.getPhotoUrl());

                return mapToDTO(artisanRepository.save(profile));
        }

        private ArtisanProfileDTO mapToDTO(ArtisanProfile profile) {
                return ArtisanProfileDTO.builder()
                                .id(profile.getId())
                                .firstName(profile.getUser().getFirstName())
                                .lastName(profile.getUser().getLastName())
                                .email(profile.getUser().getEmail())
                                .phone(profile.getUser().getPhone())
                                .metier(profile.getMetier())
                                .city(profile.getCity())
                                .bio(profile.getBio())
                                .experience(profile.getExperience())
                                .photoUrl(profile.getPhotoUrl())
                                .status(profile.getStatus())
                                .services(profile.getServices() != null ? profile.getServices().stream()
                                                .map(s -> ServiceSummaryDTO.builder()
                                                                .id(s.getId())
                                                                .title(s.getTitle())
                                                                .description(s.getDescription())
                                                                .priceType(s.getPriceType())
                                                                .priceValue(s.getPriceValue())
                                                                .active(s.getActive())
                                                                .category(s.getCategory())
                                                                .city(s.getCity())
                                                                .createdAt(s.getCreatedAt())
                                                                .build())
                                                .collect(Collectors.toList()) : null)
                                .build();
        }
}
