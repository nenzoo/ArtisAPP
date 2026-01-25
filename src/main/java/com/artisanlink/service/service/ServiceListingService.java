package com.artisanlink.service.service;

import com.artisanlink.service.dto.ServiceDTO;
import java.util.List;

public interface ServiceListingService {
    List<ServiceDTO> getAllServices();

    List<ServiceDTO> searchServices(String category, String city);

    ServiceDTO getServiceById(Long id);
}
