package com.artisanlink.service.service;

import com.artisanlink.artisan.dto.ArtisanSummaryDTO;
import com.artisanlink.exception.ResourceNotFoundException;
import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.dto.ServiceSummaryDTO;
import com.artisanlink.service.model.Service;
import com.artisanlink.service.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ServiceListingServiceImpl implements ServiceListingService {

        private final ServiceRepository serviceRepository;

        @Override
        @Transactional(readOnly = true)
        public List<ServiceSummaryDTO> getAllServices() {
                return serviceRepository.findAll().stream()
                                .filter(s -> s.getActive())
                                .map(this::mapToSummaryDTO)
                                .collect(Collectors.toList());
        }

        @Override
        @Transactional(readOnly = true)
        public ServiceDTO getServiceById(Long id) {
                Service service = serviceRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Service", id));
                return mapToDTO(service);
        }

        @Override
        @Transactional(readOnly = true)
        public List<ServiceSummaryDTO> searchServices(String query, String category, String city) {
                // Simple search for now
                return serviceRepository.findAll().stream()
                                .filter(s -> s.getActive())
                                .filter(s -> query == null || s.getTitle().toLowerCase().contains(query.toLowerCase())
                                                || s.getDescription().toLowerCase().contains(query.toLowerCase()))
                                .filter(s -> category == null || s.getCategory().equalsIgnoreCase(category))
                                .filter(s -> city == null || s.getCity().equalsIgnoreCase(city))
                                .map(this::mapToSummaryDTO)
                                .collect(Collectors.toList());
        }

        private ServiceSummaryDTO mapToSummaryDTO(Service s) {
                return ServiceSummaryDTO.builder()
                                .id(s.getId())
                                .title(s.getTitle())
                                .description(s.getDescription())
                                .priceType(s.getPriceType())
                                .priceValue(s.getPriceValue())
                                .active(s.getActive())
                                .category(s.getCategory())
                                .city(s.getCity())
                                .createdAt(s.getCreatedAt())
                                .artisan(ArtisanSummaryDTO.builder()
                                                .id(s.getArtisan().getId())
                                                .firstName(s.getArtisan().getUser().getFirstName())
                                                .lastName(s.getArtisan().getUser().getLastName())
                                                .photoUrl(s.getArtisan().getPhotoUrl())
                                                .city(s.getArtisan().getCity())
                                                .build())
                                .build();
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
