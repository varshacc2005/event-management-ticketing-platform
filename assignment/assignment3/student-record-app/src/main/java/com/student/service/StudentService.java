package com.student.service;

import com.student.model.Student;
import java.util.List;
import java.util.Optional;

/**
 * Provides search operations over student records.
 */
public class StudentService {
    public Optional<Student> findById(List<Student> students, int id) {
        return students.stream()
                .filter(student -> student.getId() == id)
                .findFirst();
    }

    public List<Student> searchByName(List<Student> students, String query) {
        String lowerQuery = query.toLowerCase();
        return students.stream()
                .filter(student -> student.getName().toLowerCase().contains(lowerQuery))
                .toList();
    }
}
