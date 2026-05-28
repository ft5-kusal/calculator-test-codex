package com.forti5.calculator.calculation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record GraphRequest(
        @NotBlank String expression,
        double minX,
        double maxX,
        @Min(25) @Max(1000) Integer samples,
        AngleUnit angleUnit
) {
    public AngleUnit normalizedAngleUnit() {
        return angleUnit == null ? AngleUnit.RAD : angleUnit;
    }

    public int normalizedSamples() {
        return samples == null ? 240 : samples;
    }
}
