package com.forti5.calculator.calculation;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExpressionEvaluatorTest {
    private final ExpressionEvaluator evaluator = new ExpressionEvaluator();

    @Test
    void evaluatesOperatorPrecedenceAndPowers() {
        assertThat(evaluator.evaluate("2 + 3 * 4 ^ 2", AngleUnit.RAD)).isEqualTo(50.0d);
    }

    @Test
    void evaluatesScientificFunctionsAndDegrees() {
        assertThat(evaluator.evaluate("sin(90) + log(100)", AngleUnit.DEG)).isEqualTo(3.0d);
    }

    @Test
    void evaluatesGraphVariable() {
        assertThat(evaluator.evaluate("x^2 + 2x + 1", AngleUnit.RAD, Map.of("x", 3.0d))).isEqualTo(16.0d);
    }

    @Test
    void rejectsDivisionByZero() {
        assertThatThrownBy(() -> evaluator.evaluate("1 / 0", AngleUnit.RAD))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Division by zero");
    }
}

