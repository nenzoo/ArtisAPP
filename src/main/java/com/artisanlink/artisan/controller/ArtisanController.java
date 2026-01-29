package com.artisanlink.artisan.controller;

import com.artisanlink.artisan.dto.ArtisanProfileDTO;
import com.artisanlink.artisan.dto.CreateArtisanProfileRequest;
import com.artisanlink.artisan.dto.UpdateArtisanProfileRequest;
import com.artisanlink.artisan.service.ArtisanService;
import com.artisanlink.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ArtisanController {

    private final ArtisanService artisanService;

    @PostMapping("/artisan/profile")
    public ResponseEntity<ApiResponse<ArtisanProfileDTO>> createProfile(
            Authentication authentication,
            @Valid @RequestBody CreateArtisanProfileRequest request) {
        String email = authentication.getName();
        return ResponseEntity.ok(ApiResponse.ok("Profil artisan créé avec succès",
                artisanService.createArtisanProfile(email, request)));
    }

    @PutMapping("/artisan/profile")
    public ResponseEntity<ApiResponse<ArtisanProfileDTO>> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateArtisanProfileRequest request) {
        String email = authentication.getName();
        return ResponseEntity.ok(ApiResponse.ok("Profil artisan mis à jour",
                artisanService.updateArtisanProfile(email, request)));
    }

    @GetMapping("/artisan/me")
    public ResponseEntity<ApiResponse<ArtisanProfileDTO>> getMyProfile(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(ApiResponse.ok("Profil récupéré",
                artisanService.getMyArtisanProfile(email)));
    }

    @GetMapping("/artisans/{id}")
    public ResponseEntity<ArtisanProfileDTO> getProfile(@PathVariable Long id) {
        return ResponseEntity.ok(artisanService.getArtisanProfile(id));
    }
}
