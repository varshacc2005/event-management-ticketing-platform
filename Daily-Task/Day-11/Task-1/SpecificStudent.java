import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Day 11 (Assessment 1) - Refactored, Strongly-Typed Student Domain Class ("SpecificStudent"):
 * Replaces VagueStudent with strong typing, encapsulation, defensive copying,
 * domain validation, Comparable support, and equals/hashCode contracts.
 */
public class SpecificStudent implements Comparable<SpecificStudent> {
    private final String studentId;
    private String name;
    private String email;
    private int marks;
    private final List<String> enrolledCourses;

    public SpecificStudent(String studentId, String name, String email, int marks, List<String> courses) {
        if (studentId == null || studentId.isBlank()) {
            throw new InvalidStudentDataException("Student ID must not be blank.");
        }
        this.studentId = studentId.trim().toUpperCase();
        setName(name);
        setEmail(email);
        setMarks(marks);
        this.enrolledCourses = (courses == null) ? new ArrayList<>() : new ArrayList<>(courses);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidStudentDataException("Student name must not be blank.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        if (email == null || !email.contains("@") || email.isBlank()) {
            throw new InvalidStudentDataException("Invalid student email: " + email);
        }
        this.email = email.trim().toLowerCase();
    }

    public int getMarks() {
        return marks;
    }

    public final void setMarks(int marks) {
        if (marks < 0 || marks > 100) {
            throw new InvalidStudentDataException("Marks must be between 0 and 100 (received: " + marks + ").");
        }
        this.marks = marks;
    }

    public List<String> getEnrolledCourses() {
        return List.copyOf(enrolledCourses);
    }

    public String getGrade() {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 50) return "D";
        return "F";
    }

    @Override
    public int compareTo(SpecificStudent other) {
        return Integer.compare(other.marks, this.marks); // Descending by marks
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SpecificStudent other)) return false;
        return Objects.equals(studentId, other.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-18s | %-24s | Marks: %3d (%-2s) | Courses: %s",
                studentId, name, email, marks, getGrade(), enrolledCourses);
    }
}
