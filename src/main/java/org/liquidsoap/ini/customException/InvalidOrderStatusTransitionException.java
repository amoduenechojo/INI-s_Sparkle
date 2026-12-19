package org.liquidsoap.ini.customException;

import org.liquidsoap.ini.model.OrderStatus;

public class InvalidOrderStatusTransitionException extends RuntimeException {
    public InvalidOrderStatusTransitionException(OrderStatus from, OrderStatus to) {
        super("Cannot move an order from " + from + " to " + to);
    }
}