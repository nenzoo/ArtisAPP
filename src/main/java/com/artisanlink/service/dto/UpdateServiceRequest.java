package com.artisanlink.service.dto;

import com.artisanlink.common.enums.PriceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateServiceRequest {
    private String title;
    private String description;
    private String category;
    private PriceType priceType;
    private Double priceValue;
    private String city;
    private Boolean active;
}
