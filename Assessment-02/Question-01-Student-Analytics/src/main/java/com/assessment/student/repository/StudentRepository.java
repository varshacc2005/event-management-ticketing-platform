package com.assessment.student.repository;

import com.assessment.student.model.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentRepository {
    private final List<Student> students = new ArrayList<>();

    public void add(Student student) {
        students.add(student);
    }

    public void addAll(List<Student> initialStudents) {
        students.addAll(initialStudents);
    }

    public List<Student> findAll() {
        return List.copyOf(students);
    }
}
