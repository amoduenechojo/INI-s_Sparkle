package org.liquidsoap.ini.dto.response;

public record DeliveryInfoResponse(
        String address,
        String city,
        String state,
        String contactPhone
) {
}
