package com.studentresult.console;

import com.studentresult.dao.*;
import com.studentresult.model.*;
import com.studentresult.thread.ActivityLogger;
import com.studentresult.util.*;

import java.util.*;

public class TeacherConsole {
    
    private Scanner scanner;
    private ActivityLogger activityLogger;
    private TeacherDAO teacherDAO;
    private StudentDAO studentDAO;
    private ResultDAO resultDAO;
    private Teacher loggedInTeacher;
    
    public TeacherConsole(Scanner scanner, ActivityLogger activityLogger) {
        this.scanner = scanner;
        this.activityLogger = activityLogger;
        this.teacherDAO = new TeacherDAO();
        this.studentDAO = new StudentDAO();
        this.resultDAO = new ResultDAO();
    }
    
    public void start() {
        if (login()) {
            showTeacherMenu();
        }
    }
    
    private boolean login() {
        System.out.println("=== TEACHER LOGIN ===\n");
        
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        loggedInTeacher = teacherDAO.authenticateTeacher(username, password);
        
        if (loggedInTeacher != null) {
            System.out.println("\n Login successful!");
            System.out.println("Welcome, " + loggedInTeacher.getFullName() + "!\n");
            
            activityLogger.log(ActivityLogDAO.LOGIN, 
                "Teacher " + username + " logged in", username);
            
            pressEnterToContinue();
            return true;
        } else {
            System.out.println("\n Login failed! Invalid username or password.");
            
            activityLogger.log(ActivityLogDAO.LOGIN, 
                "Failed login attempt for username: " + username, username);
            
            pressEnterToContinue();
            return false;
        }
    }
    
    private void showTeacherMenu() {
        boolean running = true;
        
        while (running) {
            clearScreen();
            
            System.out.println("\n========================================");
            System.out.println("       TEACHER MENU");
            System.out.println("========================================");
            System.out.println("Logged in as: " + loggedInTeacher.getFullName());
            System.out.println("========================================");
            System.out.println();
            System.out.println("  1. Add Student");
            System.out.println("  2. Add Result");
            System.out.println("  3. View All Students");
            System.out.println("  4. View All Results");
            System.out.println("  5. Search Student");
            System.out.println("  6. View Statistics");
            System.out.println("  7. Backup Results to File");
            System.out.println("  8. View Activity Logs");
            System.out.println("  9. Logout");
            System.out.println();
            System.out.println("========================================");
            System.out.print("\nEnter your choice (1-9): ");
            
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();
                
                switch (choice) {
                    case 1: addStudent(); break;
                    case 2: addResult(); break;
                    case 3: viewAllStudents(); break;
                    case 4: viewAllResults(); break;
                    case 5: searchStudent(); break;
                    case 6: viewStatistics(); break;
                    case 7: backupResults(); break;
                    case 8: viewActivityLogs(); break;
                    case 9: running = false; logout(); break;
                    default: 
                        System.out.println("\n✗ Invalid choice!");
                        pressEnterToContinue();
                }
            } catch (Exception e) {
                scanner.nextLine();
                System.out.println("\n✗ Invalid input!");
                pressEnterToContinue();
            }
        }
    }
    
    private void addStudent() {
        clearScreen();
        System.out.println("\n=== ADD NEW STUDENT ===\n");
        
        System.out.print("Enter Roll Number (e.g., T400810438): ");
        String rollNumber = scanner.nextLine().trim().toUpperCase();
        
        String rollError = ValidationUtil.validateRollNumber(rollNumber);
        if (rollError != null) {
            System.out.println("\n✗ " + rollError);
            pressEnterToContinue();
            return;
        }
        
        if (studentDAO.isRollNumberExists(rollNumber)) {
            System.out.println("\n✗ Roll number already exists!");
            pressEnterToContinue();
            return;
        }
        
        System.out.print("Enter Student Name: ");
        String name = scanner.nextLine().trim();
        
        String nameError = ValidationUtil.validateName(name, "Student Name");
        if (nameError != null) {
            System.out.println("\n✗ " + nameError);
            pressEnterToContinue();
            return;
        }
        name = ValidationUtil.formatName(name);
        
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();
        
        String emailError = ValidationUtil.validateEmail(email);
        if (emailError != null) {
            System.out.println("\n " + emailError);
            pressEnterToContinue();
            return;
        }
        
        System.out.print("Enter Mother's Name: ");
        String motherName = scanner.nextLine().trim();
        
        String motherError = ValidationUtil.validateName(motherName, "Mother's Name");
        if (motherError != null) {
            System.out.println("\n " + motherError);
            pressEnterToContinue();
            return;
        }
        motherName = ValidationUtil.formatName(motherName);
        
        Student student = new Student(rollNumber, name, email, motherName, 
            loggedInTeacher.getTeacherId());
        
        if (studentDAO.addStudent(student)) {
            System.out.println("\n Student added successfully!");
            System.out.println(student.displayInfo());
            
            activityLogger.log(ActivityLogDAO.ADD_STUDENT, 
                "Added student: " + rollNumber, loggedInTeacher.getUsername());
        } else {
            System.out.println("\n Failed to add student!");
        }
        
        pressEnterToContinue();
    }
    
    private void addResult() {
        clearScreen();
        System.out.println("\n=== ADD STUDENT RESULT ===\n");
        
        System.out.print("Enter Student Roll Number: ");
        String rollNumber = scanner.nextLine().trim().toUpperCase();
        
        Student student = studentDAO.getStudentByRollNumber(rollNumber);
        
        if (student == null) {
            System.out.println("\n Student not found!");
            pressEnterToContinue();
            return;
        }
        
        if (resultDAO.isResultExists(student.getStudentId())) {
            System.out.println("\n Result already exists for this student!");
            System.out.println("Use update option to modify existing result.");
            pressEnterToContinue();
            return;
        }
        
        System.out.println("\nStudent: " + student.getStudentName());
        System.out.println("Roll Number: " + student.getRollNumber());
        System.out.println("\nEnter marks for 5 subjects (0-100):\n");
        
        double ann = getValidMarks(GradeCalculator.SUBJECT_1_NAME + " - " + GradeCalculator.SUBJECT_1_FULL);
        if (ann == -1) return;
        
        double cnn = getValidMarks(GradeCalculator.SUBJECT_2_NAME + " - " + GradeCalculator.SUBJECT_2_FULL);
        if (cnn == -1) return;
        
        double java = getValidMarks(GradeCalculator.SUBJECT_3_NAME + " - " + GradeCalculator.SUBJECT_3_FULL);
        if (java == -1) return;
        
        double faiml = getValidMarks(GradeCalculator.SUBJECT_4_NAME + " - " + GradeCalculator.SUBJECT_4_FULL);
        if (faiml == -1) return;
        
        double iot = getValidMarks(GradeCalculator.SUBJECT_5_NAME + " - " + GradeCalculator.SUBJECT_5_FULL);
        if (iot == -1) return;
        
        Result result = new Result(student.getStudentId(), ann, cnn, java, faiml, iot);
        
        System.out.println("\n--- Preview ---");
        System.out.println("Total: " + result.getTotalMarks() + " / 500");
        System.out.println("Percentage: " + String.format("%.2f", result.getPercentage()) + "%");
        System.out.println("Grade: " + result.getGrade());
        System.out.println("Status: " + result.getResultStatus());
        
        System.out.print("\nConfirm to save? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("yes") || confirm.equals("y")) {
            if (resultDAO.addResult(result)) {
                System.out.println("\n Result added successfully!");
                System.out.println(result.displayResult());
                
                activityLogger.log(ActivityLogDAO.ADD_RESULT, 
                    "Added result for student: " + rollNumber, loggedInTeacher.getUsername());
                
                System.out.print("\nSave result to file? (yes/no): ");
                String saveFile = scanner.nextLine().trim().toLowerCase();
                
                if (saveFile.equals("yes") || saveFile.equals("y")) {
                    String filePath = FileHandler.backupResultToTextFile(student, result);
                    if (filePath != null) {
                        System.out.println(" Result saved to: " + filePath);
                    }
                }
            } else {
                System.out.println("\n Failed to add result!");
            }
        } else {
            System.out.println("\n Operation cancelled.");
        }
        
        pressEnterToContinue();
    }
    
    private double getValidMarks(String subjectName) {
        System.out.print(subjectName + ": ");
        
        try {
            double marks = scanner.nextDouble();
            scanner.nextLine();
            
            if (!GradeCalculator.isValidMarks(marks)) {
                System.out.println(" Invalid marks! Must be between 0 and 100.");
                pressEnterToContinue();
                return -1;
            }
            
            return marks;
        } catch (Exception e) {
            scanner.nextLine();
            System.out.println(" Invalid input! Please enter a number.");
            pressEnterToContinue();
            return -1;
        }
    }
    
    private void viewAllStudents() {
        clearScreen();
        System.out.println("\n=== ALL STUDENTS ===\n");
        
        List<Student> students = studentDAO.getAllStudents();
        
        if (students.isEmpty()) {
            System.out.println("No students found.");
        } else {
            System.out.println("Total Students: " + students.size());
            System.out.println("\n" + "=".repeat(100));
            System.out.printf("%-15s %-25s %-30s %-25s%n", 
                "Roll Number", "Name", "Email", "Mother's Name");
            System.out.println("=".repeat(100));
            
            for (Student student : students) {
                System.out.printf("%-15s %-25s %-30s %-25s%n",
                    student.getRollNumber(),
                    student.getStudentName(),
                    student.getEmail(),
                    student.getMotherName());
            }
            System.out.println("=".repeat(100));
        }
        
        pressEnterToContinue();
    }
    
    private void viewAllResults() {
        clearScreen();
        System.out.println("\n=== ALL RESULTS ===\n");
        
        List<Result> results = resultDAO.getAllResults();
        
        if (results.isEmpty()) {
            System.out.println("No results found.");
        } else {
            System.out.println("Total Results: " + results.size());
            System.out.println("\n" + "=".repeat(80));
            System.out.printf("%-12s %-10s %-12s %-8s %-10s%n", 
                "Student ID", "Total", "Percentage", "Grade", "Status");
            System.out.println("=".repeat(80));
            
            for (Result result : results) {
                Student student = studentDAO.getStudentById(result.getStudentId());
                String rollNumber = (student != null) ? student.getRollNumber() : "N/A";
                
                System.out.printf("%-12s %-10.2f %-12.2f %-8s %-10s%n",
                    rollNumber,
                    result.getTotalMarks(),
                    result.getPercentage(),
                    result.getGrade(),
                    result.getResultStatus());
            }
            System.out.println("=".repeat(80));
        }
        
        pressEnterToContinue();
    }
    
    private void searchStudent() {
        clearScreen();
        System.out.println("\n=== SEARCH STUDENT ===\n");
        
        System.out.print("Enter Roll Number or Name: ");
        String searchTerm = scanner.nextLine().trim();
        
        Student student = studentDAO.getStudentByRollNumber(searchTerm.toUpperCase());
        
        if (student == null) {
            List<Student> students = studentDAO.searchStudentsByName(searchTerm);
            
            if (students.isEmpty()) {
                System.out.println("\n No students found!");
            } else {
                System.out.println("\nFound " + students.size() + " student(s):\n");
                
                for (Student s : students) {
                    System.out.println(s.displayInfo());
                    
                    Result result = resultDAO.getResultByStudentId(s.getStudentId());
                    if (result != null) {
                        System.out.println(result.displayResult());
                    } else {
                        System.out.println("No result available for this student.\n");
                    }
                }
            }
        } else {
            System.out.println(student.displayInfo());
            
            Result result = resultDAO.getResultByStudentId(student.getStudentId());
            if (result != null) {
                System.out.println(result.displayResult());
            } else {
                System.out.println("No result available for this student.\n");
            }
        }
        
        pressEnterToContinue();
    }
    
    private void viewStatistics() {
        clearScreen();
        System.out.println("\n=== SYSTEM STATISTICS ===\n");
        
        int totalStudents = studentDAO.getStudentCount();
        int totalResults = resultDAO.getResultCount();
        int passCount = resultDAO.getPassCount();
        int failCount = resultDAO.getFailCount();
        double avgPercentage = resultDAO.getAveragePercentage();
        double highest = resultDAO.getHighestPercentage();
        double lowest = resultDAO.getLowestPercentage();
        double passRate = resultDAO.getPassPercentage();
        
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║        SYSTEM STATISTICS               ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.printf("║ Total Students     : %-17d ║%n", totalStudents);
        System.out.printf("║ Total Results      : %-17d ║%n", totalResults);
        System.out.printf("║ Students Passed    : %-17d ║%n", passCount);
        System.out.printf("║ Students Failed    : %-17d ║%n", failCount);
        System.out.printf("║ Pass Rate          : %-16.2f%% ║%n", passRate);
        System.out.printf("║ Average Percentage : %-16.2f%% ║%n", avgPercentage);
        System.out.printf("║ Highest Percentage : %-16.2f%% ║%n", highest);
        System.out.printf("║ Lowest Percentage  : %-16.2f%% ║%n", lowest);
        System.out.println("╚════════════════════════════════════════╝");
        
        pressEnterToContinue();
    }
    
    private void backupResults() {
        clearScreen();
        System.out.println("\n=== BACKUP RESULTS ===\n");
        
        List<Student> students = studentDAO.getAllStudents();
        List<FileHandler.StudentResultPair> pairs = new ArrayList<>();
        
        for (Student student : students) {
            Result result = resultDAO.getResultByStudentId(student.getStudentId());
            if (result != null) {
                pairs.add(new FileHandler.StudentResultPair(student, result));
            }
        }
        
        if (pairs.isEmpty()) {
            System.out.println("No results to backup.");
        } else {
            String filePath = FileHandler.backupMultipleResultsToTextFile(pairs, null);
            
            if (filePath != null) {
                System.out.println(" Backup completed successfully!");
                System.out.println("File: " + filePath);
                System.out.println("Total results: " + pairs.size());
                
                activityLogger.log(ActivityLogDAO.FILE_BACKUP, 
                    "Backed up " + pairs.size() + " results", 
                    loggedInTeacher.getUsername());
            } else {
                System.out.println(" Backup failed!");
            }
        }
        
        pressEnterToContinue();
    }
    
    private void viewActivityLogs() {
        clearScreen();
        System.out.println("\n=== RECENT ACTIVITY LOGS ===\n");
        
        ActivityLogDAO logDAO = new ActivityLogDAO();
        List<Map<String, Object>> logs = logDAO.getRecentLogs(20);
        
        logDAO.displayLogs(logs);
        
        pressEnterToContinue();
    }
    
    private void logout() {
        activityLogger.log(ActivityLogDAO.LOGOUT, 
            "Teacher " + loggedInTeacher.getUsername() + " logged out", 
            loggedInTeacher.getUsername());
        
        System.out.println("\n Logged out successfully!");
        pressEnterToContinue();
    }
    
    private void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++) System.out.println();
        }
    }
    
    private void pressEnterToContinue() {
        System.out.print("\nPress ENTER to continue... ");
        scanner.nextLine();
    }
}