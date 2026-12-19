package org.liquidsoap.ini.dto.response;

import org.liquidsoap.ini.model.AuthProvider;
import org.liquidsoap.ini.model.Role;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Role role,
        AuthProvider authProvider,
        boolean isActive
) {
}
