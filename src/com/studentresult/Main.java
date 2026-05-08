package com.studentresult;

import com.studentresult.console.TeacherConsole;
import com.studentresult.console.StudentConsole;
import com.studentresult.thread.ActivityLogger;
import com.studentresult.dao.ActivityLogDAO;
import com.studentresult.util.FileHandler;

import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static ActivityLogger activityLogger;
    public static void main(String[] args) {
        // Initialize application
        initializeApplication();
        showWelcomeScreen();
        boolean running = true;
        
        while (running) {
            int choice = showMainMenu();
            
            switch (choice) {
                case 1:
                    openTeacherConsole();
                    break;
                    
                case 2:
                    openStudentConsole();
                    break;
                    
                case 3:
                    running = false;
                    break;
                    
                default:
                    System.out.println("\n✗ Invalid choice! Please select 1, 2, or 3.");
            }
        }
        
        shutdownApplication();
    }

    private static void initializeApplication() {
        System.out.println("\n========================================");
        System.out.println("   INITIALIZING APPLICATION...");
        System.out.println("========================================\n");
        
        try {
            System.out.print("Initializing file directories... ");
            FileHandler.initializeDirectories();
            
            System.out.print("→ Starting activity logger thread... ");
            activityLogger = ActivityLogger.getInstance();
            activityLogger.start();
            System.out.println("Done");
            
            activityLogger.log(ActivityLogDAO.SYSTEM_START, 
                             "Student Result Management System started", 
                             "SYSTEM");
            
            System.out.println("\nApplication initialized successfully!\n");
            
            Thread.sleep(500);
            
        } catch (Exception e) {
            System.err.println("\nError initializing application: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void showWelcomeScreen() {
        clearScreen();
        
        System.out.println("\n");
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                            ║");
        System.out.println("║        STUDENT RESULT MANAGEMENT SYSTEM                    ║");
        System.out.println("║                                                            ║");
        System.out.println("║        Console-Based Application                           ║");
        System.out.println("║        Version 1.0                                         ║");
        System.out.println("║                                                            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("\n");
        
        pressEnterToContinue();
    }

    private static int showMainMenu() {
        clearScreen();
        
        System.out.println("\n========================================");
        System.out.println("           MAIN MENU");
        System.out.println("========================================");
        System.out.println();
        System.out.println("  1. Teacher Login");
        System.out.println("  2. Student - View Result");
        System.out.println("  3. Exit");
        System.out.println();
        System.out.println("========================================");
        System.out.print("\nEnter your choice (1-3): ");
        
        try {
            int choice = scanner.nextInt();
            scanner.nextLine();
            return choice;
        } catch (Exception e) {
            scanner.nextLine(); 
            return -1;
        }
    }

    private static void openTeacherConsole() {
        clearScreen();
        
        System.out.println("\n========================================");
        System.out.println("       TEACHER PORTAL");
        System.out.println("========================================\n");
        
        // Create and start teacher console
        TeacherConsole teacherConsole = new TeacherConsole(scanner, activityLogger);
        teacherConsole.start();
    }

    private static void openStudentConsole() {
        clearScreen();
        
        System.out.println("\n========================================");
        System.out.println("       STUDENT PORTAL");
        System.out.println("========================================\n");
        
        // Create and start student console
        StudentConsole studentConsole = new StudentConsole(scanner, activityLogger);
        studentConsole.start();
    }

    private static void shutdownApplication() {
        clearScreen();
        
        System.out.println("\n========================================");
        System.out.println("   SHUTTING DOWN APPLICATION...");
        System.out.println("========================================\n");
        
        try {
            if (activityLogger != null) {
                System.out.print("Logging system shutdown... ");
                activityLogger.log(ActivityLogDAO.SYSTEM_SHUTDOWN, 
                                 "Student Result Management System shutdown", 
                                 "SYSTEM");
                
                Thread.sleep(1000);
                System.out.println("Done");
                System.out.print("Stopping activity logger thread... ");
                activityLogger.stop();
                System.out.println("Done");
            }
            System.out.print(" Closing resources... ");
            if (scanner != null) {
                scanner.close();
            }
            System.out.println("Done");
            
            System.out.println("\nApplication shutdown complete!");
            System.out.println("\n========================================");
            System.out.println("   THANK YOU FOR USING OUR SYSTEM!");
            System.out.println("========================================\n");
            
        } catch (Exception e) {
            System.err.println("\nError during shutdown: " + e.getMessage());
        }
    }

    private static void clearScreen() {
        try {

            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {

            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }

    private static void pressEnterToContinue() {
        System.out.print("\nPress ENTER to continue... ");
        scanner.nextLine();
    }
}
