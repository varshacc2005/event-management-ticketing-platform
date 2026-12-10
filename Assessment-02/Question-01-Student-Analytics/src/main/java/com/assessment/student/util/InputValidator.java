package com.assessment.student.util;

/**
 * Validates student fields and mark ranges.
 */
public final class InputValidator {
    private InputValidator() {
    }

    public static boolean isValidId(String id) {
        return id != null && !id.trim().isEmpty();
    }

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    public static boolean isValidDepartment(String department) {
        return department != null && !department.trim().isEmpty();
    }

    public static boolean isValidSemester(int semester) {
        return semester >= 1 && semester <= 8;
    }

    public static boolean isValidMarks(double marks) {
        return marks >= 0.0 && marks <= 100.0;
    }
}
