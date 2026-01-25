package com.artisanlink.service.dto;

import com.artisanlink.artisan.dto.ArtisanSummaryDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceDTO {
    private Long id;
    private String title;
    private String description;
    private Double price;
    private String category;
    private String city;
    private LocalDateTime createdAt;
    private ArtisanSummaryDTO artisan;
}
