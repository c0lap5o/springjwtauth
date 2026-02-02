package com.c0lap5o.JWTAuthenticationBackend.dto;

import com.c0lap5o.JWTAuthenticationBackend.entities.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserDto {
    private Long id;

    private String username;

    private String email;

    private String password;

    private Set<Role> roles = new HashSet<>();

    private Boolean locked;

    private Boolean enabled;

    private OffsetDateTime created;

    private OffsetDateTime lastLogin;

    private boolean credentialsExpired;

    private Boolean isFirstLogin;


}
