package com.student.analyzer;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

/**
 * Generates a self-created stack trace for debugging and stack trace inspection practice.
 */
public class StackTraceDemo {

    /**
     * Intentionally triggers an {@link IndexOutOfBoundsException} by accessing
     * an out-of-range index on an empty score list, returning the formatted stack trace.
     */
    public static String captureSampleStackTrace() {
        try {
            loadTopScore(List.of());
            return "No exception thrown";
        } catch (RuntimeException ex) {
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            return sw.toString().trim();
        }
    }

    private static int loadTopScore(List<Integer> sortedScores) {
        return extractFirstElement(sortedScores);
    }

    private static int extractFirstElement(List<Integer> list) {
        // Deliberate defect for stack trace analysis: no emptiness check before get(0)
        return list.get(0);
    }
}
