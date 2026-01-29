package com.artisanlink.artisan.controller;

import com.artisanlink.artisan.service.ArtisanServiceManagementService;
import com.artisanlink.common.ApiResponse;
import com.artisanlink.service.dto.CreateServiceRequest;
import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.dto.UpdateServiceRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artisan/services")
@RequiredArgsConstructor
public class ArtisanServiceController {

    private final ArtisanServiceManagementService artisanServiceManagementService;

    @PostMapping
    public ResponseEntity<ApiResponse<ServiceDTO>> createService(
            Authentication authentication,
            @Valid @RequestBody CreateServiceRequest request) {
        String email = authentication.getName();
        return ResponseEntity.ok(ApiResponse.ok("Service créé avec succès",
                artisanServiceManagementService.createService(email, request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceDTO>> updateService(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody UpdateServiceRequest request) {
        String email = authentication.getName();
        return ResponseEntity.ok(ApiResponse.ok("Service mis à jour",
                artisanServiceManagementService.updateService(email, id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteService(
            @PathVariable Long id,
            Authentication authentication) {
        String email = authentication.getName();
        artisanServiceManagementService.deleteService(email, id);
        return ResponseEntity.ok(ApiResponse.ok("Service supprimé", null));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ServiceDTO>>> getMyServices(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(ApiResponse.ok("Liste de vos services",
                artisanServiceManagementService.getMyServices(email)));
    }
}
