package org.liquidsoap.ini.model;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryInfo {

    @Column(name = "delivery_address")
    private String address;

    @Column(name = "delivery_city")
    private String city;

    @Column(name = "delivery_state")
    private String state;

    @Column(name = "delivery_phone")
    private String contactPhone;
}
