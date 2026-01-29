package com.artisanlink.service.controller;

import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.dto.ServiceSummaryDTO;
import com.artisanlink.service.service.ServiceListingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceListingService serviceListingService;

    @GetMapping
    public ResponseEntity<List<ServiceSummaryDTO>> getAllServices() {
        return ResponseEntity.ok(serviceListingService.getAllServices());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceDTO> getService(@PathVariable Long id) {
        return ResponseEntity.ok(serviceListingService.getServiceById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ServiceSummaryDTO>> searchServices(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city) {
        return ResponseEntity.ok(serviceListingService.searchServices(query, category, city));
    }
}
