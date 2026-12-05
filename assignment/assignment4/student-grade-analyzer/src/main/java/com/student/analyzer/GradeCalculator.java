package com.student.analyzer;

import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * Core grade calculation and student name formatting service.
 */
public class GradeCalculator {

    private static final double PASS_THRESHOLD = 50.0;

    /**
     * Normalizes and capitalizes a student's name using Apache Commons Lang {@link StringUtils}.
     */
    public String formatStudentName(String rawName) {
        if (StringUtils.isBlank(rawName)) {
            throw new IllegalArgumentException("Student name must not be null or blank.");
        }
        String normalized = StringUtils.normalizeSpace(rawName).toLowerCase();
        String[] parts = normalized.split(" ");
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                formatted.append(' ');
            }
            formatted.append(StringUtils.capitalize(parts[i]));
        }
        return formatted.toString();
    }

    /**
     * Calculates the average score after dropping the single lowest score.
     *
     * <p><strong>Logical Defect History (Fixed):</strong><br>
     * An earlier draft computed {@code int average = (total - lowest) / scores.size();},
     * which caused two silent logical defects:
     * <ol>
     *   <li>Integer division truncated fractional decimals (e.g., 85.5 became 85.0).</li>
     *   <li>Dividing by {@code scores.size()} instead of {@code scores.size() - 1}
     *       undercounted the remaining scores after dropping the lowest score.</li>
     * </ol>
     * Both defects were identified using IDE breakpoints and variable inspection.</p>
     */
    public double calculateAverageExcludingLowest(List<Integer> scores) {
        if (scores == null || scores.size() < 2) {
            throw new IllegalArgumentException("At least 2 scores are required to drop the lowest score.");
        }

        int total = 0;
        int lowest = Integer.MAX_VALUE;
        for (int score : scores) {
            if (score < 0 || score > 100) {
                throw new IllegalArgumentException("Score out of range (0-100): " + score);
            }
            total += score;
            if (score < lowest) {
                lowest = score;
            }
        }

        int adjustedTotal = total - lowest;
        int remainingCount = scores.size() - 1;
        return (double) adjustedTotal / remainingCount;
    }

    /**
     * Evaluates whether a calculated average meets the passing threshold.
     */
    public boolean isPassing(double average) {
        return average >= PASS_THRESHOLD;
    }
}
