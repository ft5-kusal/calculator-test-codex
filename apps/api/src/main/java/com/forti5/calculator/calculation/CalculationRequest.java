package com.forti5.calculator.calculation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CalculationRequest(
        @NotBlank String expression,
        @NotNull CalculatorMode mode,
        AngleUnit angleUnit
) {
    public AngleUnit normalizedAngleUnit() {
        return angleUnit == null ? AngleUnit.RAD : angleUnit;
    }
}

