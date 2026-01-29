package com.artisanlink.service.dto;

import com.artisanlink.common.enums.PriceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateServiceRequest {
    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    @NotBlank(message = "La catégorie est obligatoire")
    private String category;

    @NotNull(message = "Le type de prix est obligatoire")
    private PriceType priceType;

    @NotNull(message = "La valeur du prix est obligatoire")
    @Positive(message = "Le prix doit être positif")
    private Double priceValue;

    @NotBlank(message = "La ville est obligatoire")
    private String city;

    private Boolean active;
}
