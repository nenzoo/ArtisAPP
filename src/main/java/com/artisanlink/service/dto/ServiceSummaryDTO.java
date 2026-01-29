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
public class ServiceSummaryDTO {
    private Long id;
    private String title;
    private String description;
    private PriceType priceType;
    private Double priceValue;
    private Boolean active;
    private String category;
    private String city;
    private LocalDateTime createdAt;
    private ArtisanSummaryDTO artisan;
}
