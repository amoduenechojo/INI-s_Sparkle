package org.liquidsoap.ini.customException;

public class CannotManageSuperAdminException extends RuntimeException {
    public CannotManageSuperAdminException() {
        super("Super Admin accounts cannot be managed through this endpoint");
    }
}