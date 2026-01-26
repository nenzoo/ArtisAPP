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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtisanServiceImpl implements ArtisanService {

        private final ArtisanRepository artisanRepository;
        private final UserRepository userRepository;

        @Override
        @Transactional(readOnly = true)
        public ArtisanProfileDTO getArtisanProfile(Long id) {
                ArtisanProfile artisan = artisanRepository.findByIdWithServices(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Artisan", id));

                return mapToDTO(artisan);
        }

        @Override
        @Transactional
        public ArtisanProfileDTO createArtisanProfile(String firebaseUid, CreateArtisanProfileRequest request) {
                // Vérifier que l'utilisateur existe
                User user = userRepository.findByFirebaseUid(firebaseUid)
                                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

                // Vérifier qu'il n'a pas déjà un profil artisan
                if (artisanRepository.findByUserId(user.getId()).isPresent()) {
                        throw new RuntimeException("Un profil artisan existe déjà pour cet utilisateur");
                }

                // Créer le profil artisan
                ArtisanProfile artisanProfile = ArtisanProfile.builder()
                                .metier(request.getMetier())
                                .city(request.getCity())
                                .bio(request.getBio())
                                .experience(request.getExperience())
                                .photoUrl(request.getPhotoUrl())
                                .status(ArtisanStatus.PENDING)
                                .user(user)
                                .build();

                artisanProfile = artisanRepository.save(artisanProfile);

                // Ajouter le rôle ARTISAN à l'utilisateur
                user.getRoles().add(Role.ARTISAN);
                userRepository.save(user);

                return mapToDTO(artisanProfile);
        }

        @Override
        @Transactional
        public ArtisanProfileDTO updateArtisanProfile(String firebaseUid, UpdateArtisanProfileRequest request) {
                // Récupérer le profil artisan de l'utilisateur
                ArtisanProfile artisanProfile = artisanRepository.findByUserFirebaseUid(firebaseUid)
                                .orElseThrow(() -> new ResourceNotFoundException("Profil artisan non trouvé"));

                // Mettre à jour les champs si fournis
                if (request.getMetier() != null && !request.getMetier().isEmpty()) {
                        artisanProfile.setMetier(request.getMetier());
                }
                if (request.getCity() != null && !request.getCity().isEmpty()) {
                        artisanProfile.setCity(request.getCity());
                }
                if (request.getBio() != null) {
                        artisanProfile.setBio(request.getBio());
                }
                if (request.getExperience() != null) {
                        artisanProfile.setExperience(request.getExperience());
                }
                if (request.getPhotoUrl() != null) {
                        artisanProfile.setPhotoUrl(request.getPhotoUrl());
                }

                artisanProfile = artisanRepository.save(artisanProfile);
                return mapToDTO(artisanProfile);
        }

        @Override
        @Transactional(readOnly = true)
        public ArtisanProfileDTO getMyArtisanProfile(String firebaseUid) {
                ArtisanProfile artisanProfile = artisanRepository.findByUserFirebaseUid(firebaseUid)
                                .orElseThrow(() -> new ResourceNotFoundException("Profil artisan non trouvé"));
                return mapToDTO(artisanProfile);
        }

        private ArtisanProfileDTO mapToDTO(ArtisanProfile artisan) {
                return ArtisanProfileDTO.builder()
                                .id(artisan.getId())
                                .firstName(artisan.getUser().getFirstName())
                                .lastName(artisan.getUser().getLastName())
                                .metier(artisan.getMetier())
                                .bio(artisan.getBio())
                                .photoUrl(artisan.getPhotoUrl())
                                .experience(artisan.getExperience())
                                .status(artisan.getStatus())
                                .city(artisan.getCity())
                                .services(artisan.getServices() != null ? artisan.getServices().stream()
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
