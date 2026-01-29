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
    private String email;
    private String phone;
    private String metier;
    private String city;
    private String bio;
    private Integer experience;
    private String photoUrl;
    private ArtisanStatus status;
    private List<ServiceSummaryDTO> services;
}
