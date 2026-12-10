package com.assessment.student.model;

public record Student(
        String studentId,
        String studentName,
        String department,
        int semester,
        double subject1,
        double subject2,
        double subject3
) {
    public double totalMarks() {
        return subject1 + subject2 + subject3;
    }

    public double percentage() {
        return totalMarks() / 3.0;
    }
}
