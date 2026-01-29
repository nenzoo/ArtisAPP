package com.artisanlink.service.dto;

import com.artisanlink.artisan.dto.ArtisanSummaryDTO;
import com.artisanlink.common.enums.PriceType;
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
    private String category;
    private PriceType priceType;
    private Double priceValue;
    private String city;
    private Boolean active;
    private LocalDateTime createdAt;
    private ArtisanSummaryDTO artisan;
}
