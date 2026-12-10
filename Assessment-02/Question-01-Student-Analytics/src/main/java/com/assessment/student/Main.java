package com.assessment.student;

import com.assessment.student.data.SampleData;
import com.assessment.student.repository.StudentRepository;
import com.assessment.student.service.AnalyticsService;
import com.assessment.student.service.ReportService;
import com.assessment.student.service.StudentService;
import com.assessment.student.ui.ConsoleMenu;

/**
 * Application entry point for the Student Performance Analytics System.
 */
public class Main {
    public static void main(String[] args) {
        StudentRepository repository = new StudentRepository();
        repository.addAll(SampleData.getInitialStudents());

        StudentService studentService = new StudentService(repository);
        AnalyticsService analyticsService = new AnalyticsService();
        ReportService reportService = new ReportService();

        ConsoleMenu menu = new ConsoleMenu(studentService, analyticsService, reportService);
        menu.start();
    }
}
