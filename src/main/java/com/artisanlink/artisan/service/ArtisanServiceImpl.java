package com.artisanlink.artisan.service;

import com.artisanlink.artisan.dto.ArtisanProfileDTO;
import com.artisanlink.artisan.model.ArtisanProfile;
import com.artisanlink.artisan.repository.ArtisanRepository;
import com.artisanlink.exception.ResourceNotFoundException;
import com.artisanlink.service.dto.ServiceSummaryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtisanServiceImpl implements ArtisanService {

        private final ArtisanRepository artisanRepository;

        @Override
        @Transactional(readOnly = true)
        public ArtisanProfileDTO getArtisanProfile(Long id) {
                ArtisanProfile artisan = artisanRepository.findByIdWithServices(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Artisan", id));

                return ArtisanProfileDTO.builder()
                                .id(artisan.getId())
                                .firstName(artisan.getUser().getFirstName())
                                .lastName(artisan.getUser().getLastName())
                                .bio(artisan.getBio())
                                .photoUrl(artisan.getPhotoUrl())
                                .rating(artisan.getRating())
                                .city(artisan.getCity())
                                .services(artisan.getServices().stream()
                                                .map(s -> ServiceSummaryDTO.builder()
                                                                .id(s.getId())
                                                                .title(s.getTitle())
                                                                .description(s.getDescription())
                                                                .price(s.getPrice())
                                                                .category(s.getCategory())
                                                                .city(s.getCity())
                                                                .createdAt(s.getCreatedAt())
                                                                .build())
                                                .collect(Collectors.toList()))
                                .build();
        }
}
