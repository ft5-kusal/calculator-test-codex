package com.forti5.calculator.calculation;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

@Component
public class ExpressionEvaluator {
    public double evaluate(String expression, AngleUnit angleUnit) {
        return evaluate(expression, angleUnit, Map.of());
    }

    public double evaluate(String expression, AngleUnit angleUnit, Map<String, Double> variables) {
        Parser parser = new Parser(expression, angleUnit, variables);
        double value = parser.parseExpression();
        parser.requireEnd();
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Result is not finite");
        }
        return value;
    }

    private static final class Parser {
        private final String input;
        private final AngleUnit angleUnit;
        private final Map<String, Double> variables;
        private int position;

        private Parser(String input, AngleUnit angleUnit, Map<String, Double> variables) {
            this.input = input;
            this.angleUnit = angleUnit;
            this.variables = variables;
        }

        private double parseExpression() {
            double value = parseTerm();
            while (true) {
                skipWhitespace();
                if (match('+')) {
                    value += parseTerm();
                } else if (match('-')) {
                    value -= parseTerm();
                } else {
                    return value;
                }
            }
        }

        private double parseTerm() {
            double value = parsePower();
            while (true) {
                skipWhitespace();
                if (match('*')) {
                    value *= parsePower();
                } else if (match('/')) {
                    double divisor = parsePower();
                    if (divisor == 0.0d) {
                        throw new IllegalArgumentException("Division by zero");
                    }
                    value /= divisor;
                } else if (peekImplicitMultiplication()) {
                    value *= parsePower();
                } else {
                    return value;
                }
            }
        }

        private double parsePower() {
            double value = parseUnary();
            skipWhitespace();
            if (match('^')) {
                value = Math.pow(value, parsePower());
            }
            return value;
        }

        private double parseUnary() {
            skipWhitespace();
            if (match('+')) {
                return parseUnary();
            }
            if (match('-')) {
                return -parseUnary();
            }
            return parseFactorial();
        }

        private double parseFactorial() {
            double value = parsePrimary();
            while (true) {
                skipWhitespace();
                if (!match('!')) {
                    return value;
                }
                value = factorial(value);
            }
        }

        private double parsePrimary() {
            skipWhitespace();
            if (match('(')) {
                double value = parseExpression();
                expect(')');
                return value;
            }
            if (isDigit(peek()) || peek() == '.') {
                return parseNumber();
            }
            if (isIdentifierStart(peek())) {
                return parseIdentifier();
            }
            throw new IllegalArgumentException("Unexpected token at position " + position);
        }

        private double parseNumber() {
            int start = position;
            while (isDigit(peek()) || peek() == '.') {
                position++;
            }
            if (peek() == 'e' || peek() == 'E') {
                position++;
                if (peek() == '+' || peek() == '-') {
                    position++;
                }
                while (isDigit(peek())) {
                    position++;
                }
            }
            return Double.parseDouble(input.substring(start, position));
        }

        private double parseIdentifier() {
            int start = position;
            while (isIdentifierPart(peek())) {
                position++;
            }
            String name = input.substring(start, position).toLowerCase(Locale.ROOT);
            skipWhitespace();
            if (match('(')) {
                double argument = parseExpression();
                expect(')');
                return applyFunction(name, argument);
            }
            if ("pi".equals(name)) {
                return Math.PI;
            }
            if ("e".equals(name)) {
                return Math.E;
            }
            if (variables.containsKey(name)) {
                return variables.get(name);
            }
            throw new IllegalArgumentException("Unknown identifier: " + name);
        }

        private double applyFunction(String name, double argument) {
            return switch (name) {
                case "sin" -> Math.sin(toRadiansIfNeeded(argument));
                case "cos" -> Math.cos(toRadiansIfNeeded(argument));
                case "tan" -> Math.tan(toRadiansIfNeeded(argument));
                case "asin" -> fromRadiansIfNeeded(Math.asin(argument));
                case "acos" -> fromRadiansIfNeeded(Math.acos(argument));
                case "atan" -> fromRadiansIfNeeded(Math.atan(argument));
                case "sqrt" -> Math.sqrt(argument);
                case "ln" -> Math.log(argument);
                case "log" -> Math.log10(argument);
                case "abs" -> Math.abs(argument);
                case "exp" -> Math.exp(argument);
                case "floor" -> Math.floor(argument);
                case "ceil" -> Math.ceil(argument);
                case "round" -> Math.rint(argument);
                default -> throw new IllegalArgumentException("Unknown function: " + name);
            };
        }

        private double toRadiansIfNeeded(double value) {
            return angleUnit == AngleUnit.DEG ? Math.toRadians(value) : value;
        }

        private double fromRadiansIfNeeded(double value) {
            return angleUnit == AngleUnit.DEG ? Math.toDegrees(value) : value;
        }

        private double factorial(double value) {
            if (value < 0 || value > 170 || value != Math.floor(value)) {
                throw new IllegalArgumentException("Factorial requires an integer from 0 to 170");
            }
            double result = 1.0d;
            for (int i = 2; i <= (int) value; i++) {
                result *= i;
            }
            return result;
        }

        private boolean peekImplicitMultiplication() {
            skipWhitespace();
            char next = peek();
            return next == '(' || isIdentifierStart(next);
        }

        private void requireEnd() {
            skipWhitespace();
            if (position != input.length()) {
                throw new IllegalArgumentException("Unexpected token at position " + position);
            }
        }

        private void expect(char expected) {
            skipWhitespace();
            if (!match(expected)) {
                throw new IllegalArgumentException("Expected '" + expected + "' at position " + position);
            }
        }

        private boolean match(char expected) {
            if (peek() == expected) {
                position++;
                return true;
            }
            return false;
        }

        private char peek() {
            return position < input.length() ? input.charAt(position) : '\0';
        }

        private void skipWhitespace() {
            while (Character.isWhitespace(peek())) {
                position++;
            }
        }

        private boolean isDigit(char value) {
            return value >= '0' && value <= '9';
        }

        private boolean isIdentifierStart(char value) {
            return Character.isLetter(value);
        }

        private boolean isIdentifierPart(char value) {
            return Character.isLetterOrDigit(value) || value == '_';
        }
    }
}

