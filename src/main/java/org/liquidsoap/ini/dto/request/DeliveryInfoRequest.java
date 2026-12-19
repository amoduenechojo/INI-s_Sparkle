package org.liquidsoap.ini.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DeliveryInfoRequest(@NotBlank String address,
                                  @NotBlank String city,
                                  @NotBlank String state,
                                  @NotBlank String contactPhone) {
}
