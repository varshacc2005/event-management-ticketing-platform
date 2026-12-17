package com.varsha.assignment6.service;

import com.varsha.assignment6.dto.StudentPatchRequest;
import com.varsha.assignment6.dto.StudentRequest;
import com.varsha.assignment6.dto.StudentResponse;
import com.varsha.assignment6.entity.Student;
import com.varsha.assignment6.exception.StudentNotFoundException;
import com.varsha.assignment6.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<StudentResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public StudentResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists: " + request.email());
        }
        Student student = new Student();
        applyFullUpdate(student, request);
        return toResponse(repository.save(student));
    }

    @Transactional
    public StudentResponse replace(Long id, StudentRequest request) {
        Student student = findOrThrow(id);
        applyFullUpdate(student, request);
        return toResponse(repository.save(student));
    }

    @Transactional
    public StudentResponse patch(Long id, StudentPatchRequest request) {
        Student student = findOrThrow(id);
        if (request.name() != null) student.setName(request.name());
        if (request.email() != null) student.setEmail(request.email());
        if (request.department() != null) student.setDepartment(request.department());
        if (request.semester() != null) student.setSemester(request.semester());
        return toResponse(repository.save(student));
    }

    @Transactional
    public void delete(Long id) {
        Student student = findOrThrow(id);
        repository.delete(student);
    }

    private Student findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void applyFullUpdate(Student student, StudentRequest request) {
        student.setName(request.name());
        student.setEmail(request.email());
        student.setDepartment(request.department());
        student.setSemester(request.semester());
    }

    private StudentResponse toResponse(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getEmail(), s.getDepartment(), s.getSemester());
    }
}
