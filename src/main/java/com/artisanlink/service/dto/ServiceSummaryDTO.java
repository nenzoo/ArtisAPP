package com.artisanlink.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceSummaryDTO {
    private Long id;
    private String title;
    private String description;
    private Double price;
    private String category;
    private String city;
    private LocalDateTime createdAt;
}
