package org.liquidsoap.ini.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AdminProductResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        String imageUrl,
        boolean available,
        Instant createdAt,
        Instant updatedAt
) {
}
