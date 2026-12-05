package com.student.analyzer;

import java.util.List;

/**
 * Main entry point for Assignment 4: Student Grade Analyzer.
 */
public class App {

    public static void main(String[] args) {
        GradeCalculator calculator = new GradeCalculator();

        String studentName = calculator.formatStudentName("   varsha   c  ");
        List<Integer> scores = List.of(40, 82, 89);

        double average = calculator.calculateAverageExcludingLowest(scores);
        boolean passed = calculator.isPassing(average);

        System.out.println("=== Student Grade Analyzer (Assignment 4) ===");
        System.out.println("Student       : " + studentName);
        System.out.println("Scores        : " + scores);
        System.out.printf("Adjusted Avg  : %.2f%n", average);
        System.out.println("Result        : " + (passed ? "PASS" : "FAIL"));

        System.out.println("\n--- Self-Created Stack Trace Sample ---");
        System.out.println(StackTraceDemo.captureSampleStackTrace());
    }
}
