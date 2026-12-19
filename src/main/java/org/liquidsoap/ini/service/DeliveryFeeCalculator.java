package org.liquidsoap.ini.service;


import java.math.BigDecimal;

public interface DeliveryFeeCalculator {

    BigDecimal calculate(String city, String state, BigDecimal subtotal);

}
