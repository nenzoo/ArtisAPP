package com.artisanlink.service.service;

import com.artisanlink.artisan.dto.ArtisanSummaryDTO;
import com.artisanlink.exception.ResourceNotFoundException;
import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.model.Service;
import com.artisanlink.service.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ServiceListingServiceImpl implements ServiceListingService {

    private final ServiceRepository serviceRepository;

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<ServiceDTO> getAllServices() {
        return serviceRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<ServiceDTO> searchServices(String category, String city) {
        return serviceRepository.search(category, city).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ServiceDTO getServiceById(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service", id));
        return mapToDTO(service);
    }

    private ServiceDTO mapToDTO(Service service) {
        return ServiceDTO.builder()
                .id(service.getId())
                .title(service.getTitle())
                .description(service.getDescription())
                .priceType(service.getPriceType())
                .priceValue(service.getPriceValue())
                .active(service.getActive())
                .category(service.getCategory())
                .city(service.getCity())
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
