package org.liquidsoap.ini.customException;

import java.util.UUID;

public class OrderNotPayableException extends RuntimeException {
    public OrderNotPayableException(UUID orderId, String currentStatus) {
        super("Order " + orderId + " cannot be paid for  current status is " + currentStatus);
    }
}
