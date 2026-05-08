package com.studentresult.console;

import com.studentresult.dao.*;
import com.studentresult.model.*;
import com.studentresult.thread.ActivityLogger;
import com.studentresult.util.*;

import java.util.Scanner;

public class StudentConsole {
    
    private Scanner scanner;
    private ActivityLogger activityLogger;
    private StudentDAO studentDAO;
    private ResultDAO resultDAO;
    
    public StudentConsole(Scanner scanner, ActivityLogger activityLogger) {
        this.scanner = scanner;
        this.activityLogger = activityLogger;
        this.studentDAO = new StudentDAO();
        this.resultDAO = new ResultDAO();
    }
    
    public void start() {
        clearScreen();
        System.out.println("\n=== STUDENT RESULT PORTAL ===\n");
        System.out.println("To view your result, please provide:");
        System.out.println("1. Your Roll Number");
        System.out.println("2. Your Mother's Name (for verification)\n");
        
        System.out.print("Enter Roll Number: ");
        String rollNumber = scanner.nextLine().trim().toUpperCase();
        
        String rollError = ValidationUtil.validateRollNumber(rollNumber);
        if (rollError != null) {
            System.out.println("\n " + rollError);
            pressEnterToContinue();
            return;
        }
        
        System.out.print("Enter Mother's Name: ");
        String motherName = scanner.nextLine().trim();
        
        if (ValidationUtil.isNullOrEmpty(motherName)) {
            System.out.println("\n Mother's name cannot be empty!");
            pressEnterToContinue();
            return;
        }
        
        Student student = studentDAO.authenticateStudent(rollNumber, motherName);
        
        if (student == null) {
            System.out.println("\n Authentication failed!");
            System.out.println("Please check your Roll Number and Mother's Name.");
            
            activityLogger.log(ActivityLogDAO.VIEW_RESULT, 
                "Failed authentication attempt for roll: " + rollNumber, rollNumber);
            
            pressEnterToContinue();
            return;
        }
        
        System.out.println("\n Authentication successful!");
        
        activityLogger.log(ActivityLogDAO.VIEW_RESULT, 
            "Student viewed result", rollNumber);
        
        displayResult(student);
    }
    
    private void displayResult(Student student) {
        clearScreen();
        
        System.out.println(student.displayInfo());
        
        Result result = resultDAO.getResultByStudentId(student.getStudentId());
        
        if (result == null) {
            System.out.println("\n========================================");
            System.out.println("     NO RESULT AVAILABLE YET");
            System.out.println("========================================");
            System.out.println("\nYour result has not been published yet.");
            System.out.println("Please check back later.\n");
        } else {
            System.out.println(result.displayResult());
            
            System.out.println("\nDetailed Marks Breakdown:");
            System.out.println("=".repeat(60));
            System.out.printf("%-35s : %6.2f / 100%n", 
                GradeCalculator.SUBJECT_1_FULL, result.getANN_marks());
            System.out.printf("%-35s : %6.2f / 100%n", 
                GradeCalculator.SUBJECT_2_FULL, result.getCNN_marks());
            System.out.printf("%-35s : %6.2f / 100%n", 
                GradeCalculator.SUBJECT_3_FULL, result.getJAVA_marks());
            System.out.printf("%-35s : %6.2f / 100%n", 
                GradeCalculator.SUBJECT_4_FULL, result.getFAIML_marks());
            System.out.printf("%-35s : %6.2f / 100%n", 
                GradeCalculator.SUBJECT_5_FULL, result.getIOT_marks());
            System.out.println("=".repeat(60));
            
            System.out.println("\nPerformance Analysis:");
            System.out.println("  Highest Score: " + GradeCalculator.formatMarks(
                GradeCalculator.getHighestMarks(
                    result.getANN_marks(), 
                    result.getCNN_marks(), 
                    result.getJAVA_marks(), 
                    result.getFAIML_marks(), 
                    result.getIOT_marks())));
            
            System.out.println("  Lowest Score: " + GradeCalculator.formatMarks(
                GradeCalculator.getLowestMarks(
                    result.getANN_marks(), 
                    result.getCNN_marks(), 
                    result.getJAVA_marks(), 
                    result.getFAIML_marks(), 
                    result.getIOT_marks())));
            
            System.out.println("  Subjects Passed: " + 
                GradeCalculator.getPassedSubjectCount(
                    result.getANN_marks(), 
                    result.getCNN_marks(), 
                    result.getJAVA_marks(), 
                    result.getFAIML_marks(), 
                    result.getIOT_marks()) + " / " + GradeCalculator.TOTAL_SUBJECTS);
            
            System.out.print("\nWould you like to save this result to a file? (yes/no): ");
            String saveChoice = scanner.nextLine().trim().toLowerCase();
            
            if (saveChoice.equals("yes") || saveChoice.equals("y")) {
                String filePath = FileHandler.backupResultToTextFile(student, result);
                
                if (filePath != null) {
                    System.out.println("\n Result saved successfully!");
                    System.out.println("File location: " + filePath);
                    
                    long fileSize = FileHandler.getFileSize(filePath);
                    System.out.println("File size: " + FileHandler.formatFileSize(fileSize));
                    
                    activityLogger.log(ActivityLogDAO.EXPORT_PDF, 
                        "Student exported result to file", student.getRollNumber());
                } else {
                    System.out.println("\n Failed to save result to file!");
                }
            }
        }
        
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
