/**
 * Custom CHECKED exception thrown when a student lookup or duplicate check fails.
 */
public class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String studentId) {
        super("No student record found with ID: " + studentId);
    }
}
