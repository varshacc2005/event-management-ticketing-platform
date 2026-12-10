package com.assessment.student;

import com.assessment.student.data.SampleData;
import com.assessment.student.model.Student;
import com.assessment.student.repository.StudentRepository;
import com.assessment.student.service.AnalyticsService;
import com.assessment.student.service.ReportService;
import com.assessment.student.service.StudentService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsServiceTest {

    @Test
    void testSampleDataHasAtLeastTenStudents() {
        assertTrue(SampleData.getInitialStudents().size() >= 10);
    }

    @Test
    void testRepositoryReturnsImmutableSnapshot() {
        StudentRepository repo = new StudentRepository();
        repo.addAll(SampleData.getInitialStudents());
        List<Student> snapshot = repo.findAll();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(SampleData.getInitialStudents().get(0)));
    }

    @Test
    void testFilterAbove75() {
        AnalyticsService analytics = new AnalyticsService();
        List<Student> highScorers = analytics.filterStudentsAbovePercentage(SampleData.getInitialStudents(), 75.0);
        assertFalse(highScorers.isEmpty());
        assertTrue(highScorers.stream().allMatch(s -> s.percentage() > 75.0));
    }

    @Test
    void testFindTopper() {
        AnalyticsService analytics = new AnalyticsService();
        Optional<Student> topper = analytics.findTopper(SampleData.getInitialStudents());
        assertTrue(topper.isPresent());
        assertEquals("S004", topper.get().studentId());
    }

    @Test
    void testGroupByDepartment() {
        AnalyticsService analytics = new AnalyticsService();
        Map<String, List<Student>> grouped = analytics.groupByDepartment(SampleData.getInitialStudents());
        assertTrue(grouped.containsKey("CSE"));
        assertTrue(grouped.containsKey("IT"));
    }

    @Test
    void testSearchByIdOptional() {
        StudentRepository repo = new StudentRepository();
        repo.addAll(SampleData.getInitialStudents());
        StudentService service = new StudentService(repo);
        assertTrue(service.findById("S001").isPresent());
        assertTrue(service.findById("INVALID").isEmpty());
    }

    @Test
    void testAsyncReportGeneration() {
        ReportService reportService = new ReportService();
        String report = reportService.generateDepartmentReportAsync(SampleData.getInitialStudents()).join();
        assertTrue(report.contains("DEPARTMENT PERFORMANCE REPORT"));
        assertTrue(report.contains("CSE"));
    }
}
