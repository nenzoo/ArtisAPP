package com.artisanlink.artisan.service;

import com.artisanlink.artisan.dto.ArtisanProfileDTO;
import com.artisanlink.artisan.dto.CreateArtisanProfileRequest;
import com.artisanlink.artisan.dto.UpdateArtisanProfileRequest;

public interface ArtisanService {
    ArtisanProfileDTO getArtisanProfile(Long id);

    ArtisanProfileDTO createArtisanProfile(String firebaseUid, CreateArtisanProfileRequest request);

    ArtisanProfileDTO updateArtisanProfile(String firebaseUid, UpdateArtisanProfileRequest request);

    ArtisanProfileDTO getMyArtisanProfile(String firebaseUid);
}
