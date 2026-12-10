package com.assessment.student.data;

import com.assessment.student.model.Student;

import java.util.List;

/**
 * Provides initial sample dataset of 10 students across multiple departments.
 */
public final class SampleData {
    private SampleData() {
    }

    public static List<Student> getInitialStudents() {
        return List.of(
                new Student("S001", "Arun", "CSE", 5, 92, 88, 90),
                new Student("S002", "Priya", "IT", 5, 85, 84, 86),
                new Student("S003", "Rahul", "ECE", 4, 70, 68, 72),
                new Student("S004", "Divya", "CSE", 5, 96, 94, 95),
                new Student("S005", "Karthik", "IT", 4, 75, 74, 76),
                new Student("S006", "Meera", "ECE", 6, 82, 79, 85),
                new Student("S007", "Vikram", "MECH", 5, 64, 60, 66),
                new Student("S008", "Sneha", "CSE", 6, 89, 91, 87),
                new Student("S009", "Rohan", "MECH", 4, 78, 80, 76),
                new Student("S010", "Ananya", "IT", 6, 91, 88, 94)
        );
    }
}
