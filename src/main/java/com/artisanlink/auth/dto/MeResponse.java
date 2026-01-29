package com.artisanlink.auth.dto;

import com.artisanlink.common.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeResponse {
    private String email;
    private String firstName;
    private String lastName;
    private Set<Role> roles;
    private UserProfileResponse user;
    private String message;
}
