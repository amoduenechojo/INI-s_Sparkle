package org.liquidsoap.ini.customException;

import java.util.UUID;

public class AdminUserNotFoundException extends RuntimeException {
    public AdminUserNotFoundException(UUID id) {
        super("No administrative user found with id " + id);
    }
}