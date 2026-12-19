package org.liquidsoap.ini.dto.request;

import jakarta.validation.constraints.NotNull;
import org.liquidsoap.ini.model.OrderStatus;

public record OrderStatusUpdateRequest(@NotNull OrderStatus status) {
}
