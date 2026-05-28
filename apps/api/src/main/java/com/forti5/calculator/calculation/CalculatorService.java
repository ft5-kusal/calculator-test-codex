package com.forti5.calculator.calculation;

import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CalculatorService {
    private final ExpressionEvaluator evaluator;
    private final HistoryRepository historyRepository;
    private final DecimalFormat resultFormat;

    public CalculatorService(ExpressionEvaluator evaluator, HistoryRepository historyRepository) {
        this.evaluator = evaluator;
        this.historyRepository = historyRepository;
        this.resultFormat = new DecimalFormat("0.############", DecimalFormatSymbols.getInstance(Locale.US));
    }

    public CalculationResponse calculate(CalculationRequest request) {
        AngleUnit angleUnit = request.normalizedAngleUnit();
        double value = evaluator.evaluate(request.expression(), angleUnit);
        String result = resultFormat.format(value);
        HistoryEntry entry = historyRepository.save(request.expression(), result, request.mode(), angleUnit);
        return new CalculationResponse(entry.id(), entry.expression(), entry.result(), entry.mode(), entry.angleUnit(), entry.createdAt());
    }

    public GraphResponse graph(GraphRequest request) {
        if (request.maxX() <= request.minX()) {
            throw new IllegalArgumentException("maxX must be greater than minX");
        }
        int samples = request.normalizedSamples();
        List<GraphPoint> points = new ArrayList<>(samples);
        double step = (request.maxX() - request.minX()) / (samples - 1);
        for (int index = 0; index < samples; index++) {
            double x = request.minX() + (step * index);
            Double y;
            try {
                double evaluated = evaluator.evaluate(request.expression(), request.normalizedAngleUnit(), Map.of("x", x));
                y = Double.isFinite(evaluated) ? evaluated : null;
            } catch (IllegalArgumentException ex) {
                y = null;
            }
            points.add(new GraphPoint(x, y));
        }
        return new GraphResponse(request.expression(), request.minX(), request.maxX(), points);
    }

    public List<HistoryEntry> history() {
        return historyRepository.findRecent(30);
    }

    public void clearHistory() {
        historyRepository.clear();
    }
}

