package com.student.model;

/**
 * Represents a student record with ID, name, department, and GPA.
 */
public class Student {
    private final int id;
    private final String name;
    private final String department;
    private double gpa;

    public Student(int id, String name, String department, double gpa) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.gpa = gpa;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }

    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s', dept='%s', gpa=%.2f}", id, name, department, gpa);
    }
}
