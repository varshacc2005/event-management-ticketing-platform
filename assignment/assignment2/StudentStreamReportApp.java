import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Assignment 2 (Modern Java 8-21):
 * Demonstrates Stream pipelines for aggregate statistics, Optional for safe
 * search handling, switch expressions for grade mapping, and text blocks for reporting.
 */
public class StudentStreamReportApp {

    private static final int PASS_MARK = 50;

    public static void main(String[] args) {
        List<Student> students = createStudentList();

        // 1. Stream pipelines for passed count, highest mark, and average mark
        long passedCount = students.stream()
                .filter(student -> student.marks() >= PASS_MARK)
                .count();

        int highestMark = students.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);

        double averageMark = students.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        // Build formatted grade rows using Stream + switch expression
        String gradeRows = students.stream()
                .map(student -> String.format(
                        "| %-4d | %-18s | %5d | %-5s | %-6s |",
                        student.studentId(),
                        student.name(),
                        student.marks(),
                        mapMarkToGrade(student.marks()),
                        student.marks() >= PASS_MARK ? "PASS" : "FAIL"
                ))
                .collect(Collectors.joining(System.lineSeparator()));

        // 2. Optional to safely handle student searches (found and not-found cases)
        String foundSearchResult = formatSearchResult(findStudentById(students, 106), 106);
        String missingSearchResult = formatSearchResult(findStudentById(students, 999), 999);

        // 3. Text-block based report
        String report = """
                ====================================================================
                             STUDENT PERFORMANCE REPORT (MODERN JAVA)
                ====================================================================
                Total Students  : %d
                Passed (>= 50)  : %d
                Failed (< 50)   : %d
                Highest Mark    : %d
                Average Mark    : %.2f
                --------------------------------------------------------------------
                | ID   | Name               | Marks | Grade | Status |
                --------------------------------------------------------------------
                %s
                --------------------------------------------------------------------
                Optional Search Results:
                  - Search ID 106 : %s
                  - Search ID 999 : %s
                ====================================================================
                """.formatted(
                students.size(),
                passedCount,
                students.size() - passedCount,
                highestMark,
                averageMark,
                gradeRows,
                foundSearchResult,
                missingSearchResult
        );

        System.out.print(report);

        // Additional Optional demonstration using ifPresentOrElse
        System.out.println();
        findStudentById(students, 110).ifPresentOrElse(
                student -> System.out.println("Direct Optional check -> Found top scorer: "
                        + student.name() + " (" + student.marks() + ", Grade " + mapMarkToGrade(student.marks()) + ")"),
                () -> System.out.println("Direct Optional check -> Student not found.")
        );
        findStudentById(students, 404).ifPresentOrElse(
                student -> System.out.println("Direct Optional check -> Found: " + student.name()),
                () -> System.out.println("Direct Optional check -> No student exists with ID 404 (handled safely).")
        );
    }

    /**
     * Searches for a student by ID and returns an Optional to represent absence safely.
     */
    public static Optional<Student> findStudentById(List<Student> students, int studentId) {
        return students.stream()
                .filter(student -> student.studentId() == studentId)
                .findFirst();
    }

    /**
     * Converts an Optional<Student> into a safe human-readable status message.
     */
    private static String formatSearchResult(Optional<Student> result, int searchedId) {
        return result
                .map(s -> String.format("Found -> %s (Marks: %d, Grade: %s)",
                        s.name(), s.marks(), mapMarkToGrade(s.marks())))
                .orElse("No student found with ID " + searchedId);
    }

    /**
     * Maps numeric marks (0-100) to letter grades using a Java switch expression.
     */
    public static String mapMarkToGrade(int marks) {
        return switch (marks / 10) {
            case 10, 9 -> "A+";
            case 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };
    }

    /**
     * Creates and returns an immutable list of 12 Student records.
     */
    private static List<Student> createStudentList() {
        return List.of(
                new Student(101, "Aarav Sharma", 92),
                new Student(102, "Diya Patel", 45),
                new Student(103, "Rohan Verma", 78),
                new Student(104, "Sneha Iyer", 50),
                new Student(105, "Vikram Nair", 38),
                new Student(106, "Ananya Gupta", 86),
                new Student(107, "Karthik Rao", 64),
                new Student(108, "Meera Krishnan", 49),
                new Student(109, "Siddharth Joshi", 73),
                new Student(110, "Pooja Deshmukh", 95),
                new Student(111, "Nikhil Menon", 55),
                new Student(112, "Tanvi Kulkarni", 29)
        );
    }
}
