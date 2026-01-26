package com.artisanlink.artisan.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateArtisanProfileRequest {

    @NotBlank(message = "Le métier est obligatoire")
    private String metier;

    @NotBlank(message = "La ville est obligatoire")
    private String city;

    private String bio;

    @Min(value = 0, message = "L'expérience doit être positive")
    private Integer experience;

    private String photoUrl;
}
