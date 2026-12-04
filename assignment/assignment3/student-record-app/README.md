# Student Record Application

A lightweight Java/Maven console application for managing student records, built to demonstrate Git fundamentals and collaboration workflows.

## Features
- Store student ID, name, department, and GPA
- Display formatted student records
- Search students by ID or name (added via feature branch)

## Project Structure
```text
student-record-app/
├── .gitignore
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── student/
                    ├── App.java
                    └── model/
                        └── Student.java
```

## Build & Run
Using Maven:
```bash
mvn compile exec:java -Dexec.mainClass="com.student.App"
```

Using `javac` / `java` directly:
```bash
javac -d target/classes src/main/java/com/student/model/Student.java src/main/java/com/student/App.java
java -cp target/classes com.student.App
```

## Remote Collaboration
Verified remote push and pull workflow.
