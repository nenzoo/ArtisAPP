package com.artisanlink.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileResponse {
    private Long id;
    private String firebaseUid;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private java.util.Set<com.artisanlink.common.enums.Role> roles;
}
