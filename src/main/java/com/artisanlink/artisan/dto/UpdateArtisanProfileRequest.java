package com.artisanlink.artisan.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateArtisanProfileRequest {

    private String metier;

    private String city;

    private String bio;

    @Min(value = 0, message = "L'expérience doit être positive")
    private Integer experience;

    private String photoUrl;
}
