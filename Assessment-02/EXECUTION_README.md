# Execution Guide – Assessment 2

## Question 1 – Student Performance Analytics (Java 17 + Maven)

### 1. Run Interactive Console Application
```powershell
cd "C:\Users\Lenovo\Downloads\Assessment-02\Assessment-02\Question-01-Student-Analytics"
java -cp target\classes com.assessment.student.Main
```

### 2. Build and Run Unit Tests (JUnit 5)
```powershell
cd "C:\Users\Lenovo\Downloads\Assessment-02\Assessment-02\Question-01-Student-Analytics"
& "$env:USERPROFILE\.maven\apache-maven-3.9.9\bin\mvn.cmd" clean test
```

---

## Question 2 – Online Course Enrollment & Analytics (MySQL 8.0)

First, navigate to the SQL folder:
```powershell
cd "C:\Users\Lenovo\Downloads\Assessment-02\Assessment-02\Question-02-Course-Enrollment\sql"
```

### 1. Overall Run (All Scripts in Order)
```powershell
(Get-ChildItem *.sql | Sort-Object Name | ForEach-Object { "SOURCE $($_.FullName -replace '\\','/');" }) | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

### 2. Run Individual SQL Scripts (By Choice)

**01. Create Database**
```powershell
Get-Content 01_create_database.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

**02. Create Tables**
```powershell
Get-Content 02_create_tables.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

**03. Insert Sample Data**
```powershell
Get-Content 03_insert_sample_data.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

**04. CRUD Operations**
```powershell
Get-Content 04_crud_operations.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

**05. Filtering Queries (`WHERE`, `BETWEEN`)**
```powershell
Get-Content 05_filtering_queries.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

**06. Join Queries (`INNER JOIN`, `LEFT JOIN`)**
```powershell
Get-Content 06_join_queries.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

**07. Analytics Queries (`GROUP BY`, `HAVING`, `SUM()`)**
```powershell
Get-Content 07_analytics_queries.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

**08. Views and Indexes**
```powershell
Get-Content 08_views_and_indexes.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

**09. Transactions (`COMMIT` & `ROLLBACK`)**
```powershell
Get-Content 09_transactions.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```

**10. Pending Payments Query**
```powershell
Get-Content 10_pending_payments.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -t
```
