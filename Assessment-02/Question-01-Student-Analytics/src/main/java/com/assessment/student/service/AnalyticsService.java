package com.assessment.student.service;

import com.assessment.student.model.Student;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Provides stream-based analytics: filtering, averages, topper, ranking, and grouping.
 */
public class AnalyticsService {

    public List<Student> filterStudentsAbovePercentage(List<Student> students, double threshold) {
        Predicate<Student> highScorer = student -> student.percentage() > threshold;
        return students.stream()
                .filter(highScorer)
                .toList();
    }

    public double calculateAveragePercentage(List<Student> students) {
        return students.stream()
                .mapToDouble(Student::percentage)
                .average()
                .orElse(0.0);
    }

    public Optional<Student> findTopper(List<Student> students) {
        return students.stream()
                .max(Comparator.comparingDouble(Student::totalMarks));
    }

    public List<Student> rankStudentsByTotalMarks(List<Student> students) {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::totalMarks).reversed())
                .toList();
    }

    public Map<String, List<Student>> groupByDepartment(List<Student> students) {
        return students.stream()
                .collect(Collectors.groupingBy(Student::department));
    }
}
