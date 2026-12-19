package org.liquidsoap.ini.payment;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class PaymentReferenceGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final String HEX_CHARS = "0123456789ABCDEF";
    private final SecureRandom random = new SecureRandom();

    public String generate() {
        String datePart = LocalDate.now().format(DATE_FORMAT);
        StringBuilder suffix = new StringBuilder(6);
        for (int index = 0; index < 6; index++) {
            suffix.append(HEX_CHARS.charAt(random.nextInt(HEX_CHARS.length())));
        }
        return "ISP-ORD-" + datePart + "-" + suffix;
    }
}
