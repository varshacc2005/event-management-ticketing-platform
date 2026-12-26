package com.varsha.assignment8;

import org.springframework.stereotype.Service;

@Service
public class GradeService {

    public interface AuditRepository {
        void recordGrade(int marks, String grade);
    }

    private final AuditRepository auditRepository;

    public GradeService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public String calculateGrade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
        String grade;
        if (marks >= 75) {
            grade = "DISTINCTION";
        } else if (marks >= 50) {
            grade = "PASS";
        } else {
            grade = "FAIL";
        }
        if (auditRepository != null) {
            auditRepository.recordGrade(marks, grade);
        }
        return grade;
    }
}
