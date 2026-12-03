import java.util.ArrayList;
import java.util.List;

/**
 * Day 11 (Assessment 1) - Initial Unreviewed Student Model ("VagueStudent"):
 * Demonstrates common issues in unreviewed AI-generated starter code:
 * - Public mutable fields without encapsulation
 * - Weak/vague types (Object score, unvalidated String fields)
 * - Direct exposure of mutable list
 * - Missing equals/hashCode and exception validation
 */
public class VagueStudent {
    public String id;
    public String name;
    public String email;
    public Object marks; // Vague untyped field
    public List<String> courses = new ArrayList<>();

    public VagueStudent(String id, String name, String email, Object marks) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.marks = marks;
    }

    public List<String> getCourses() {
        return courses; // Leaks internal mutable list
    }
}
