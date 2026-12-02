import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Assignment 1:
 * Demonstrates storing at least ten Student records in a collection and processing
 * them using Predicate, Function, and Consumer functional interfaces.
 */
public class StudentFilterApp {

    private static final int PASS_MARK = 50;

    public static void main(String[] args) {
        List<Student> students = createStudentList();

        // 1. Predicate: checks whether a student scored 50 or above
        Predicate<Student> hasPassed = student -> student.marks() >= PASS_MARK;

        // 2. Function: converts a Student record into a formatted display string
        Function<Student, String> toDisplayString = student -> String.format(
                "ID: %-4d | Name: %-18s | Marks: %3d | Status: PASS",
                student.studentId(),
                student.name(),
                student.marks()
        );

        // 3. Consumer: prints the resulting string to standard output
        Consumer<String> printResult = System.out::println;

        printResult.accept("=== Assignment 1: Functional Interfaces (Predicate, Function, Consumer) ===");
        printResult.accept("Total students in collection: " + students.size());
        printResult.accept("Students scoring " + PASS_MARK + " or above:");
        printResult.accept("------------------------------------------------------------------");

        int passedCount = 0;
        for (Student student : students) {
            if (hasPassed.test(student)) {
                String display = toDisplayString.apply(student);
                printResult.accept(display);
                passedCount++;
            }
        }

        printResult.accept("------------------------------------------------------------------");
        printResult.accept("Passed count: " + passedCount + " / " + students.size());
    }

    /**
     * Creates and returns a collection of 12 Student records.
     */
    private static List<Student> createStudentList() {
        List<Student> students = new ArrayList<>();
        students.add(new Student(101, "Aarav Sharma", 92));
        students.add(new Student(102, "Diya Patel", 45));
        students.add(new Student(103, "Rohan Verma", 78));
        students.add(new Student(104, "Sneha Iyer", 50));
        students.add(new Student(105, "Vikram Nair", 38));
        students.add(new Student(106, "Ananya Gupta", 86));
        students.add(new Student(107, "Karthik Rao", 64));
        students.add(new Student(108, "Meera Krishnan", 49));
        students.add(new Student(109, "Siddharth Joshi", 73));
        students.add(new Student(110, "Pooja Deshmukh", 95));
        students.add(new Student(111, "Nikhil Menon", 55));
        students.add(new Student(112, "Tanvi Kulkarni", 29));
        return List.copyOf(students);
    }
}
