package org.liquidsoap.ini.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ConfigurableFlatDeliveryFeeCalculator implements DeliveryFeeCalculator {

    private final BigDecimal flatFee;

    public ConfigurableFlatDeliveryFeeCalculator(@Value("${app.delivery.flat-fee}") BigDecimal flatFee) {
        this.flatFee = flatFee;
    }

    @Override
    public BigDecimal calculate(String city, String state, BigDecimal subtotal) {
        return flatFee;
    }
}

