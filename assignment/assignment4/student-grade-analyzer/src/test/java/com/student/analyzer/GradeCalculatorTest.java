package com.student.analyzer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @Test
    void formatStudentName_normalizesWhitespaceAndCapitalization() {
        assertEquals("Varsha C", calculator.formatStudentName("   varsha   c  "));
    }

    @Test
    void formatStudentName_throwsOnBlankInput() {
        assertThrows(IllegalArgumentException.class, () -> calculator.formatStudentName("   "));
    }

    @Test
    void calculateAverageExcludingLowest_preservesDecimalsAndUsesRemainingCount() {
        // Scores: [40, 82, 89] -> drop 40 -> (82 + 89) / 2 = 85.50
        double avg = calculator.calculateAverageExcludingLowest(List.of(40, 82, 89));
        assertEquals(85.5, avg, 0.001);
        assertTrue(calculator.isPassing(avg));
    }

    @Test
    void calculateAverageExcludingLowest_belowThresholdFails() {
        double avg = calculator.calculateAverageExcludingLowest(List.of(20, 45, 50));
        assertEquals(47.5, avg, 0.001);
        assertFalse(calculator.isPassing(avg));
    }

    @Test
    void calculateAverageExcludingLowest_rejectsFewerThanTwoScores() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateAverageExcludingLowest(List.of(90)));
    }

    @Test
    void stackTraceDemo_capturesIndexOutOfBoundsException() {
        String trace = StackTraceDemo.captureSampleStackTrace();
        assertTrue(trace.contains("IndexOutOfBoundsException"));
        assertTrue(trace.contains("StackTraceDemo.extractFirstElement"));
    }
}
