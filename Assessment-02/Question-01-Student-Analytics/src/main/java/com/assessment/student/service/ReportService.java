package com.assessment.student.service;

import com.assessment.student.model.Student;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Generates synchronous and asynchronous department-wise performance reports.
 */
public class ReportService {

    public String generateDepartmentReport(List<Student> students) {
        List<Student> snapshot = List.copyOf(students);
        if (snapshot.isEmpty()) {
            return "No student records available to generate report.";
        }

        Map<String, List<Student>> byDept = snapshot.stream()
                .collect(Collectors.groupingBy(Student::department, TreeMap::new, Collectors.toList()));

        StringBuilder sb = new StringBuilder()
                .append("\n=== DEPARTMENT PERFORMANCE REPORT ===\n")
                .append(String.format("%-10s %-10s %-14s %-15s%n", "Dept", "Students", "Avg %", "Topper"))
                .append("-".repeat(52)).append("\n");

        byDept.forEach((dept, deptStudents) -> sb.append(formatDepartmentRow(dept, deptStudents)));
        return sb.toString();
    }

    private String formatDepartmentRow(String dept, List<Student> deptStudents) {
        double totalPct = 0.0;
        Student topper = deptStudents.get(0);

        for (Student s : deptStudents) {
            totalPct += s.percentage();
            if (s.totalMarks() > topper.totalMarks()) {
                topper = s;
            }
        }

        double avgPct = totalPct / deptStudents.size();
        String topperInfo = String.format("%s (%.1f%%)", topper.studentName(), topper.percentage());

        return String.format("%-10s %-10d %-14.2f %-15s%n",
                dept, deptStudents.size(), avgPct, topperInfo);
    }

    public CompletableFuture<String> generateDepartmentReportAsync(List<Student> students) {
        List<Student> snapshot = List.copyOf(students);
        return CompletableFuture.supplyAsync(() -> generateDepartmentReport(snapshot));
    }
}
