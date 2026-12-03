import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Day 11 (Assessment 1 - Core Java Checkpoint):
 * Manages SpecificStudent records using Collections (Map, Set, List),
 * custom checked & unchecked exceptions, and OOP encapsulation.
 */
public class StudentService {
    private final Map<String, SpecificStudent> studentsById = new HashMap<>();
    private final Set<String> registeredEmails = new HashSet<>();

    public void registerStudent(SpecificStudent student) {
        if (student == null) {
            throw new InvalidStudentDataException("Student cannot be null.");
        }
        if (studentsById.containsKey(student.getStudentId())) {
            throw new InvalidStudentDataException("Duplicate student ID: " + student.getStudentId());
        }
        if (!registeredEmails.add(student.getEmail())) {
            throw new InvalidStudentDataException("Duplicate email already registered: " + student.getEmail());
        }
        studentsById.put(student.getStudentId(), student);
    }

    public SpecificStudent findById(String studentId) throws StudentNotFoundException {
        SpecificStudent found = studentsById.get(studentId == null ? null : studentId.trim().toUpperCase());
        if (found == null) {
            throw new StudentNotFoundException(studentId);
        }
        return found;
    }

    public void updateMarks(String studentId, int newMarks) throws StudentNotFoundException {
        SpecificStudent student = findById(studentId);
        student.setMarks(newMarks);
    }

    public List<SpecificStudent> getLeaderboard() {
        List<SpecificStudent> sorted = new ArrayList<>(studentsById.values());
        Collections.sort(sorted);
        return List.copyOf(sorted);
    }

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("   DAY 11: ASSESSMENT 1 - CORE JAVA CHECKPOINT      ");
        System.out.println("====================================================");

        // 1. Illustrate why VagueStudent was replaced
        VagueStudent vague = new VagueStudent("", null, "bad-email", "ninety");
        vague.getCourses().add("Unvalidated Course");
        System.out.println("VagueStudent permitted blank ID and String marks ('" + vague.marks + "').");

        // 2. Demonstrate SpecificStudent + StudentService
        StudentService service = new StudentService();
        service.registerStudent(new SpecificStudent(
                "STU-01", "Aarav Sharma", "aarav@campus.edu", 92, List.of("Core Java", "SQL")));
        service.registerStudent(new SpecificStudent(
                "STU-02", "Diya Patel", "diya@campus.edu", 78, List.of("Core Java", "Git")));
        service.registerStudent(new SpecificStudent(
                "STU-03", "Rohan Verma", "rohan@campus.edu", 86, List.of("Streams", "Concurrency")));

        System.out.println("\n--- Leaderboard (Sorted via Comparable) ---");
        for (SpecificStudent s : service.getLeaderboard()) {
            System.out.println("  " + s);
        }

        // 3. Checked & Unchecked Exception Handling Scenarios
        System.out.println("\n--- Exception & Validation Checks ---");
        try {
            service.updateMarks("STU-02", 84);
            System.out.println("Updated STU-02 -> " + service.findById("STU-02"));
            service.findById("STU-999"); // Triggers checked StudentNotFoundException
        } catch (StudentNotFoundException ex) {
            System.out.println("[CHECKED EXCEPTION CAUGHT] " + ex.getMessage());
        }

        try {
            service.registerStudent(new SpecificStudent(
                    "STU-04", "Duplicate Mail", "aarav@campus.edu", 65, List.of("Java")));
        } catch (InvalidStudentDataException ex) {
            System.out.println("[UNCHECKED DUPLICATE CHECK] " + ex.getMessage());
        }

        try {
            service.registerStudent(new SpecificStudent(
                    "STU-05", "Invalid Marks", "stu05@campus.edu", 150, List.of("Java")));
        } catch (InvalidStudentDataException ex) {
            System.out.println("[UNCHECKED RANGE CHECK] " + ex.getMessage());
        }
    }
}
