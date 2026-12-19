package org.liquidsoap.ini.customException;

public class AccountLinkingRequiredException extends RuntimeException {
    public AccountLinkingRequiredException(String email) {
        super("An account already exists for " + email +
                " using email/password. Please sign in with your password instead.");
    }
}