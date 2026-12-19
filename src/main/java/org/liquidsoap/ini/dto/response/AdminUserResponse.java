package org.liquidsoap.ini.dto.response;

import org.liquidsoap.ini.model.Role;

import java.time.Instant;
import java.util.UUID;

public record AdminUserResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Role role,
        boolean isActive,
        Instant createdAt
) {
}
