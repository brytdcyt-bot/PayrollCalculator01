package com.pluralsight;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PayrollCalculator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Employee> employees = new ArrayList<>();

        // Load the employee data
        File file = new File("employees.csv");
        System.out.println("Working directory: " + System.getProperty("user.dir"));

        if (!file.exists()) {
            System.out.println("Error: File not found at " + file.getAbsolutePath());
            System.out.println("Make sure employees.csv is in your project root directory.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] tokens = line.split("\\|");

                if (tokens.length < 4) continue;

                int id = Integer.parseInt(tokens[0]);
                String name = tokens[1];
                double hours = Double.parseDouble(tokens[2]);
                double rate = Double.parseDouble(tokens[3]);

                employees.add(new Employee(id, name, hours, rate));
            }

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return;
        }

        // Interactive menu
        boolean running = true;
        while (running) {
            System.out.println("\n=== PAYROLL CALCULATOR ===");
            System.out.println("1. View all employee payrolls");
            System.out.println("2. Find employee by ID");
            System.out.println("3. View total payroll cost");
            System.out.println("4. Exit");
            System.out.print("Select an option: ");

            String input = scanner.nextLine();

            switch (input) {
                case "1":
                    System.out.printf("\n%-10s %-20s %-10s%n", "ID", "Name", "Gross Pay");
                    System.out.println("--------------------------------------------------");
                    for (Employee e : employees) {
                        System.out.printf("%-10d %-20s $%,.2f%n",
                                e.getEmployeeId(), e.getName(), e.getGrossPay());
                    }
                    break;

                case "2":
                    System.out.print("\nEnter employee ID: ");
                    try {
                        int searchId = Integer.parseInt(scanner.nextLine());
                        boolean found = false;

                        for (Employee e : employees) {
                            if (e.getEmployeeId() == searchId) {
                                System.out.printf("Employee: %s%nHours Worked: %.2f%nPay Rate: $%.2f%nGross Pay: $%.2f%n",
                                        e.getName(), e.getHoursWorked(), e.getPayRate(), e.getGrossPay());
                                found = true;
                                break;
                            }
                        }

                        if (!found) {
                            System.out.println("No employee found with ID " + searchId);
                        }
                    } catch (NumberFormatException ex) {
                        System.out.println("Invalid input. Please enter a numeric ID.");
                    }
                    break;

                case "3":
                    double totalPayroll = 0;
                    for (Employee e : employees) {
                        totalPayroll += e.getGrossPay();
                    }
                    System.out.printf("\nTotal Payroll Cost: $%,.2f%n", totalPayroll);
                    break;

                case "4":
                    System.out.println("\nExiting Payroll Calculator. Goodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Please enter 1-4.");
            }
        }

        scanner.close();
    }
}