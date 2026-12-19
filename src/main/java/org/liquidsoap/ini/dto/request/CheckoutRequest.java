package org.liquidsoap.ini.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.liquidsoap.ini.model.MethodOfDelivery;

import java.util.List;

public record CheckoutRequest(@NotEmpty @Valid List<OrderItemRequest> items,
                              @NotNull MethodOfDelivery methodOfDelivery,

                              // Required only when fulfillmentMethod is DELIVERY — validated in the
                              // service layer, since that condition can't be expressed with a plain
                              // bean-validation annotation.
                              @Valid DeliveryInfoRequest deliveryInfo) {
}
