package com.pluralsight;

public class Employee {
    private int employeeId;
    private String name;
    private double hoursWorked;
    private double payRate;

    // Constructor
    public Employee(int employeeId, String name, double hoursWorked, double payRate) {
        this.employeeId = employeeId;
        this.name = name;
        this.hoursWorked = hoursWorked;
        this.payRate = payRate;
    }

    // Getters and setters
    public int getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(double hoursWorked) {
        this.hoursWorked = hoursWorked;
    }

    public double getPayRate() {
        return payRate;
    }

    public void setPayRate(double payRate) {
        this.payRate = payRate;
    }

    // Gross pay calculation
    public double getGrossPay() {
        double grossPay;

        // Optional: handle overtime (over 40 hrs = 1.5x rate)
        if (hoursWorked > 40) {
            double overtimeHours = hoursWorked - 40;
            grossPay = (40 * payRate) + (overtimeHours * payRate * 1.5);
        } else {
            grossPay = hoursWorked * payRate;
        }

        return grossPay;
    }
}

