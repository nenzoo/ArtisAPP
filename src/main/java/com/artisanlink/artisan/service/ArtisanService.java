package com.artisanlink.artisan.service;

import com.artisanlink.artisan.dto.ArtisanProfileDTO;
import com.artisanlink.artisan.dto.CreateArtisanProfileRequest;
import com.artisanlink.artisan.dto.UpdateArtisanProfileRequest;

public interface ArtisanService {
    ArtisanProfileDTO getArtisanProfile(Long id);

    ArtisanProfileDTO createArtisanProfile(String email, CreateArtisanProfileRequest request);

    ArtisanProfileDTO updateArtisanProfile(String email, UpdateArtisanProfileRequest request);

    ArtisanProfileDTO getMyArtisanProfile(String email);
}
