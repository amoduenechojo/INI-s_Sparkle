package org.liquidsoap.ini.customException;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productName, int requested, int available) {
        super("Only " + available + " unit(s) of " + productName +
                " are available, but " + requested + " were requested");
    }
}