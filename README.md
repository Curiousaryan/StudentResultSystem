# 🎓 Student Result Management System

![Java](https://img.shields.io/badge/Java-17+-orange?style=for-the-badge&logo=openjdk)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue?style=for-the-badge&logo=mysql)
![JDBC](https://img.shields.io/badge/JDBC-Connectivity-success?style=for-the-badge)
![OOP](https://img.shields.io/badge/OOP-Java-red?style=for-the-badge)

A console-based **Student Result Management System** developed in Java using **JDBC** and **MySQL**. The application enables teachers to manage student records and examination results while allowing students to securely view their academic performance.

The project demonstrates object-oriented programming principles, layered architecture, JDBC database connectivity, multithreading, file handling, and input validation.

---

# 📌 Project Overview

The system provides separate interfaces for teachers and students.

Teachers can:

- Manage student records
- Record examination results
- Generate result reports
- Maintain activity logs

Students can:

- View their results
- Check grades
- Access academic performance

The project follows a clean architecture that separates presentation, business logic, data access, and utilities.

---

# ✨ Features

## 👨‍🏫 Teacher Module

- Add Student
- Update Student Information
- Delete Student
- View Student Details
- Enter Student Marks
- Update Results
- Generate Result Reports

---

## 👨‍🎓 Student Module

- View Personal Result
- Check Grades
- View Academic Performance

---

## 📊 Result Management

- Calculate Total Marks
- Calculate Percentage
- Automatic Grade Calculation
- Store Results in Database

---

## 📂 File Management

- Export Results
- Automatic Backup Generation
- Save Reports to Files

---

## ⚡ Activity Logging

- Background Activity Logger
- Track Application Events
- Store User Activities

---

## ✅ Validation

- Input Validation
- Database Validation
- Error Handling
- Exception Management

---

# 🏗 System Architecture

```
                User
                  │
                  ▼
        Console Interface
      (Teacher / Student)
                  │
                  ▼
          Business Logic
                  │
                  ▼
             DAO Layer
                  │
                  ▼
           JDBC Connection
                  │
                  ▼
            MySQL Database
```

---

# 📂 Project Structure

```
src
│
├── com.studentresult
│
├── console
│     ├── TeacherConsole
│     └── StudentConsole
│
├── dao
│     ├── StudentDAO
│     ├── TeacherDAO
│     ├── ResultDAO
│     └── ActivityLogDAO
│
├── database
│     ├── DatabaseConfig
│     └── DatabaseConnection
│
├── model
│     ├── Student
│     ├── Teacher
│     └── Result
│
├── thread
│     └── ActivityLogger
│
├── util
│     ├── GradeCalculator
│     ├── ValidationUtil
│     └── FileHandler
│
└── Main.java
```

---

# 🛠 Technology Stack

## Language

- Java

## Database

- MySQL

## Database Connectivity

- JDBC

## Concepts Used

- Object-Oriented Programming
- DAO Design Pattern
- Exception Handling
- Multithreading
- File Handling
- Collections
- Input Validation

---

# 💾 Database

The project uses **MySQL** for persistent data storage.

Main Tables:

- Student
- Teacher
- Result
- Activity Log

---

# ▶ Getting Started

## Clone Repository

```bash
git clone https://github.com/Curiousaryan/StudentResultSystem.git
```

---

## Configure Database

Create a MySQL database.

```sql
CREATE DATABASE student_result_system;
```

Update the database configuration in:

```
DatabaseConfig.java
```

```java
DB_URL=jdbc:mysql://localhost:3306/student_result_system
DB_USERNAME=your_username
DB_PASSWORD=your_password
```

---

## Compile

```bash
javac -d bin src/**/*.java
```

---

## Run

```bash
java com.studentresult.Main
```

---

# 📈 Workflow

```
Start Application
       │
       ▼
Select User Type
       │
 ┌─────┴─────┐
 │           │
 ▼           ▼
Teacher    Student
 │           │
 ▼           ▼
CRUD      View Result
 │           │
 └─────┬─────┘
       ▼
 Database
```

---

# 🎯 Learning Objectives

This project demonstrates practical implementation of:

- JDBC Connectivity
- MySQL Integration
- DAO Pattern
- Multithreading
- File Handling
- Object-Oriented Programming
- Layered Architecture
- Exception Handling
- Java Collections

---

# 🚀 Future Enhancements

- Java Swing Interface
- Spring Boot REST API
- Role-Based Authentication
- Password Encryption
- PDF Result Generation
- Email Notifications
- REST API Integration
- Docker Support
- Unit Testing (JUnit)
- Admin Dashboard

---



# 👨‍💻 Author

**Aryan**

Java Backend Developer | Spring Boot Enthusiast | AI Learner

**GitHub:** https://github.com/Curiousaryan

---

# ⭐ Show Your Support

If you found this project useful, consider giving it a **Star ⭐** on GitHub.
