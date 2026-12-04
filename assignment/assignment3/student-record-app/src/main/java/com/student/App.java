package com.student;

import com.student.model.Student;
import com.student.service.StudentService;
import java.util.List;

/**
 * Entry point for the Student Record Application.
 */
public class App {
    private static final String APP_TITLE = "=== Student Record Management System v1.1 (GPA Scale: 10.0 | Honor Roll Enabled) ===";

    public static void main(String[] args) {
        System.out.println(APP_TITLE);

        List<Student> students = List.of(
                new Student(101, "Aarav Sharma", "Computer Science", 8.9),
                new Student(102, "Diya Nair", "Electronics", 9.2),
                new Student(103, "Rohan Verma", "Mechanical", 7.8)
        );

        System.out.println("Registered Students:");
        students.forEach(System.out::println);

        StudentService service = new StudentService();
        System.out.println("\nSearch by ID (102):");
        service.findById(students, 102).ifPresent(System.out::println);

        System.out.println("\nSearch by Name ('ar'):");
        service.searchByName(students, "ar").forEach(System.out::println);
    }
}
