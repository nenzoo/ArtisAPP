package com.artisanlink.artisan.dto;

import com.artisanlink.common.enums.ArtisanStatus;
import com.artisanlink.service.dto.ServiceSummaryDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArtisanProfileDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String metier;
    private String bio;
    private String photoUrl;
    private Integer experience;
    private ArtisanStatus status;
    private String city;
    private List<ServiceSummaryDTO> services;
}
