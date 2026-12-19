package org.liquidsoap.ini.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PickupInfoProvider {

    private final String instructions;

    public PickupInfoProvider(@Value("${app.pickup.instructions:}") String instructions) {
        this.instructions = instructions;
    }

    public String getInstructions() {
        return instructions.isBlank() ? null : instructions;
    }
}