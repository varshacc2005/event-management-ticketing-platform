package com.assessment.student.ui;

import com.assessment.student.model.Student;
import com.assessment.student.service.AnalyticsService;
import com.assessment.student.service.ReportService;
import com.assessment.student.service.StudentService;
import com.assessment.student.util.InputValidator;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * Menu-driven console interface for the Student Performance Analytics System.
 */
public class ConsoleMenu {
    private final StudentService studentService;
    private final AnalyticsService analyticsService;
    private final ReportService reportService;
    private final Scanner scanner;

    public ConsoleMenu(
            StudentService studentService,
            AnalyticsService analyticsService,
            ReportService reportService
    ) {
        this.studentService = studentService;
        this.analyticsService = analyticsService;
        this.reportService = reportService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> handleAddStudent();
                case 2 -> printStudents(studentService.getAllStudents());
                case 3 -> handleSearchById();
                case 4 -> handleFilterAbove75();
                case 5 -> handleAverageMarks();
                case 6 -> handleFindTopper();
                case 7 -> handleDisplayRankings();
                case 8 -> handleGroupByDepartment();
                case 9 -> System.out.println(reportService.generateDepartmentReport(studentService.getAllStudents()));
                case 10 -> handleAsyncReport();
                case 11 -> {
                    System.out.println("Exiting Student Performance Analytics System. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please enter a number between 1 and 11.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("   STUDENT PERFORMANCE ANALYTICS SYSTEM");
        System.out.println("   Academic Management Console | v1.0");
        System.out.println("==========================================");
        System.out.println("1. Add Student");
        System.out.println("2. Display All Students");
        System.out.println("3. Search Student by ID");
        System.out.println("4. Filter Students Above 75%");
        System.out.println("5. Calculate Average Marks");
        System.out.println("6. Identify Class Topper");
        System.out.println("7. Display Student Rankings");
        System.out.println("8. Group Students by Department");
        System.out.println("9. Department Performance Report");
        System.out.println("10. Generate Asynchronous Report");
        System.out.println("11. Exit Application");
    }

    private void handleAddStudent() {
        String id = readNonEmpty("Enter Student ID (e.g., S011): ", InputValidator::isValidId);
        String name = readNonEmpty("Enter Student Name: ", InputValidator::isValidName);
        String dept = readNonEmpty("Enter Department (e.g., CSE, IT, ECE): ", InputValidator::isValidDepartment).toUpperCase();
        int semester = readSemester();
        double s1 = readMarks("Enter Subject 1 Marks (0-100): ");
        double s2 = readMarks("Enter Subject 2 Marks (0-100): ");
        double s3 = readMarks("Enter Subject 3 Marks (0-100): ");

        Student student = new Student(id, name, dept, semester, s1, s2, s3);
        if (studentService.addStudent(student)) {
            System.out.println("Student added successfully.");
        } else {
            System.out.println("A student with ID '" + id + "' already exists.");
        }
    }

    private void handleSearchById() {
        System.out.print("Enter Student ID to search: ");
        String id = scanner.nextLine();
        Optional<Student> result = studentService.findById(id);
        if (result.isPresent()) {
            printStudents(List.of(result.get()));
        } else {
            System.out.println("No student found with ID: " + id);
        }
    }

    private void handleFilterAbove75() {
        List<Student> filtered = analyticsService.filterStudentsAbovePercentage(studentService.getAllStudents(), 75.0);
        System.out.println("\n--- Students Scoring Above 75% ---");
        printStudents(filtered);
    }

    private void handleAverageMarks() {
        double avg = analyticsService.calculateAveragePercentage(studentService.getAllStudents());
        System.out.printf("Class Average Percentage: %.2f%%%n", avg);
    }

    private void handleFindTopper() {
        Optional<Student> topper = analyticsService.findTopper(studentService.getAllStudents());
        if (topper.isPresent()) {
            System.out.println("\n--- Class Topper ---");
            printStudents(List.of(topper.get()));
        } else {
            System.out.println("No student records available.");
        }
    }

    private void handleDisplayRankings() {
        List<Student> ranked = analyticsService.rankStudentsByTotalMarks(studentService.getAllStudents());
        System.out.println("\n--- Student Rankings (By Total Marks) ---");
        printStudents(ranked);
    }

    private void handleGroupByDepartment() {
        Map<String, List<Student>> grouped = analyticsService.groupByDepartment(studentService.getAllStudents());
        System.out.println("\n--- Students Grouped by Department ---");
        for (String dept : new TreeSet<>(grouped.keySet())) {
            List<Student> deptStudents = grouped.get(dept);
            System.out.println("\nDepartment: " + dept + " (" + deptStudents.size() + ")");
            printStudents(deptStudents);
        }
    }

    private void handleAsyncReport() {
        System.out.println("Generating department report asynchronously...");
        reportService.generateDepartmentReportAsync(studentService.getAllStudents())
                .thenAccept(System.out::println)
                .join();
    }

    private void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students to display.");
            return;
        }
        System.out.printf("%-6s %-12s %-8s %-4s %-12s %-10s%n",
                "ID", "Name", "Dept.", "Sem", "Total / 300", "Percentage");
        System.out.println("-".repeat(58));
        for (Student s : students) {
            System.out.printf("%-6s %-12s %-8s %-4d %-12.0f %.2f%%%n",
                    s.studentId(), s.studentName(), s.department(), s.semester(), s.totalMarks(), s.percentage());
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private String readNonEmpty(String prompt, Predicate<String> validator) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (validator.test(input)) {
                return input;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    private int readSemester() {
        while (true) {
            int sem = readInt("Enter Semester (1-8): ");
            if (InputValidator.isValidSemester(sem)) {
                return sem;
            }
            System.out.println("Semester must be between 1 and 8.");
        }
    }

    private double readMarks(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double marks = Double.parseDouble(line);
                if (InputValidator.isValidMarks(marks)) {
                    return marks;
                }
                System.out.println("Marks must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
