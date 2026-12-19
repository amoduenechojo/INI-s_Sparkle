package org.liquidsoap.ini.customException;

import java.util.UUID;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(UUID id) {
        super("No order found with id " + id);
    }
}