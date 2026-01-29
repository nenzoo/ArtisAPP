package com.artisanlink.service.service;

import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.dto.ServiceSummaryDTO;
import java.util.List;

public interface ServiceListingService {
    List<ServiceSummaryDTO> getAllServices();

    List<ServiceSummaryDTO> searchServices(String query, String category, String city);

    ServiceDTO getServiceById(Long id);
}
