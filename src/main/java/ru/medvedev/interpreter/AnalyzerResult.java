package ru.medvedev.interpreter;

import java.util.List;

public record AnalyzerResult(
        int statusCode,
        List<String> result,
        List<String> errors
) {
}
