/**
 * Represents a student entity using a Java record with ID, name, and marks.
 */
public record Student(int studentId, String name, int marks) {

    /**
     * Compact constructor that validates field constraints.
     */
    public Student {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive: " + studentId);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100: " + marks);
        }
    }
}
