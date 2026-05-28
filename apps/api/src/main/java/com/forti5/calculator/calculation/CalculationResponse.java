package com.forti5.calculator.calculation;

import java.time.Instant;

public record CalculationResponse(
        long id,
        String expression,
        String result,
        CalculatorMode mode,
        AngleUnit angleUnit,
        Instant createdAt
) {
}

