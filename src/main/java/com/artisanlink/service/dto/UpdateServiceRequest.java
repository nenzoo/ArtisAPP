package com.artisanlink.service.dto;

import com.artisanlink.common.enums.PriceType;
import jakarta.validation.constraints.Min;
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

    private String city;

    private PriceType priceType;

    @Min(value = 0, message = "Le prix doit être positif")
    private Double priceValue;

    private Boolean active;
}
