package com.assessment.student.service;

import com.assessment.student.model.Student;
import com.assessment.student.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

/**
 * Handles student CRUD-like operations: adding, listing, and searching by ID.
 */
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public boolean addStudent(Student student) {
        if (findById(student.studentId()).isPresent()) {
            return false;
        }
        repository.add(student);
        return true;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Optional<Student> findById(String id) {
        return repository.findAll().stream()
                .filter(s -> s.studentId().equalsIgnoreCase(id.trim()))
                .findFirst();
    }
}
