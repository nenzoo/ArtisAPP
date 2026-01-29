package com.artisanlink.artisan.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @NotNull(message = "L'expérience est obligatoire")
    @Min(value = 0, message = "L'expérience ne peut pas être négative")
    private Integer experience;

    private String photoUrl;
}
