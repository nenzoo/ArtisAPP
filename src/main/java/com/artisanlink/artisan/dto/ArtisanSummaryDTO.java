package com.artisanlink.artisan.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArtisanSummaryDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String photoUrl;
    private Double rating;
}
