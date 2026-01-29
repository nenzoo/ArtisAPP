package com.artisanlink.artisan.service;

import com.artisanlink.artisan.dto.ArtisanSummaryDTO;
import com.artisanlink.artisan.model.ArtisanProfile;
import com.artisanlink.artisan.repository.ArtisanRepository;
import com.artisanlink.exception.ResourceNotFoundException;
import com.artisanlink.service.dto.CreateServiceRequest;
import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.dto.UpdateServiceRequest;
import com.artisanlink.service.model.Service;
import com.artisanlink.service.repository.ServiceRepository;
import com.artisanlink.user.model.User;
import com.artisanlink.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Slf4j
public class ArtisanServiceManagementServiceImpl implements ArtisanServiceManagementService {

    private final ServiceRepository serviceRepository;
    private final ArtisanRepository artisanRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ServiceDTO createService(String email, CreateServiceRequest request) {
        log.info("L'artisan {} crée un nouveau service: {}", email, request.getTitle());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

        ArtisanProfile artisanProfile = artisanRepository.findByUser(user)
                .orElseThrow(() -> new IllegalStateException(
                        "Vous devez créer un profil artisan avant de créer un service"));

        Service service = Service.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .priceType(request.getPriceType())
                .priceValue(request.getPriceValue())
                .city(request.getCity())
                .active(request.getActive() != null ? request.getActive() : true)
                .artisan(artisanProfile)
                .build();

        return mapToDTO(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public ServiceDTO updateService(String email, Long serviceId, UpdateServiceRequest request) {
        log.info("L'artisan {} met à jour le service id: {}", email, serviceId);
        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));

        if (!service.getArtisan().getUser().getEmail().equals(email)) {
            throw new IllegalStateException("Vous n'êtes pas autorisé à modifier ce service");
        }

        if (request.getTitle() != null)
            service.setTitle(request.getTitle());
        if (request.getDescription() != null)
            service.setDescription(request.getDescription());
        if (request.getCategory() != null)
            service.setCategory(request.getCategory());
        if (request.getPriceType() != null)
            service.setPriceType(request.getPriceType());
        if (request.getPriceValue() != null)
            service.setPriceValue(request.getPriceValue());
        if (request.getCity() != null)
            service.setCity(request.getCity());
        if (request.getActive() != null)
            service.setActive(request.getActive());

        return mapToDTO(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public void deleteService(String email, Long serviceId) {
        log.info("L'artisan {} supprime le service id: {}", email, serviceId);
        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));

        if (!service.getArtisan().getUser().getEmail().equals(email)) {
            throw new IllegalStateException("Vous n'êtes pas autorisé à supprimer ce service");
        }

        serviceRepository.delete(service);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceDTO> getMyServices(String email) {
        log.info("Récupération des services pour l'artisan avec l'email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Utilisateur non trouvé avec l'email: {}", email);
                    return new ResourceNotFoundException("Utilisateur non trouvé avec l'email: " + email);
                });

        log.debug("Utilisateur trouvé avec l'ID: {}. Recherche du profil artisan...", user.getId());

        ArtisanProfile artisanProfile = artisanRepository.findByUserId(user.getId())
                .or(() -> artisanRepository.findByUser(user))
                .orElseThrow(() -> {
                    log.warn("Profil artisan non trouvé pour l'utilisateur ID: {} (email: {})", user.getId(), email);
                    return new ResourceNotFoundException(
                            "Profil artisan non trouvé. Veuillez d'abord créer votre profil.");
                });

        log.info("Profil artisan trouvé (ID: {}). Récupération des services...", artisanProfile.getId());

        return serviceRepository.findByArtisan(artisanProfile).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private ServiceDTO mapToDTO(Service service) {
        return ServiceDTO.builder()
                .id(service.getId())
                .title(service.getTitle())
                .description(service.getDescription())
                .category(service.getCategory())
                .priceType(service.getPriceType())
                .priceValue(service.getPriceValue())
                .city(service.getCity())
                .active(service.getActive())
                .createdAt(service.getCreatedAt())
                .artisan(ArtisanSummaryDTO.builder()
                        .id(service.getArtisan().getId())
                        .firstName(service.getArtisan().getUser().getFirstName())
                        .lastName(service.getArtisan().getUser().getLastName())
                        .photoUrl(service.getArtisan().getPhotoUrl())
                        .city(service.getArtisan().getCity())
                        .build())
                .build();
    }
}
