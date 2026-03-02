package com.bigcompany;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an employee in the organizational structure.
 * <p>
 * An employee can be a regular employee, a manager with subordinates, or a CEO (employee with no manager).
 * This class tracks employee information including personal details, salary, reporting relationships,
 * and subordinate salary aggregations for efficient analysis.
 * </p>
 *
 * @author Julian Suarez
 * @version 1.0
 */
public class Employee {
    /** Unique identifier for the employee */
    private final String id;
    
    /** Employee's first name */
    private String firstName;
    
    /** Employee's last name */
    private String lastName;
    
    /** Employee's annual salary */
    private double salary;
    
    /** ID of the employee's direct manager, null for CEO */
    private String managerId;
    
    /** List of direct subordinates reporting to this employee */
    private final List<Employee> subordinates;
    
    /** Running sum of all direct subordinates' salaries for efficient average calculation */
    private double subordinateSalarySum;

    /**
     * Constructs a fully initialized Employee with all details.
     *
     * @param id the unique identifier for the employee
     * @param firstName the employee's first name
     * @param lastName the employee's last name
     * @param salary the employee's annual salary
     * @param managerId the ID of the employee's direct manager, or null if this is the CEO
     */
    public Employee(String id, String firstName, String lastName, double salary, String managerId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
        this.managerId = managerId;
        this.subordinates = new ArrayList<>();
        this.subordinateSalarySum = 0;
    }
    
    /**
     * Constructs a placeholder Employee with only an ID.
     * <p>
     * This constructor is used when an employee is referenced as a manager before their
     * full details are read from the CSV file. The details can be filled in later using
     * {@link #setDetails(String, String, double, String)}.
     * </p>
     *
     * @param id the unique identifier for the employee
     */
    public Employee(String id) {
        this.id = id;
        this.subordinates = new ArrayList<>();
        this.subordinateSalarySum = 0;
    }
    
    /**
     * Fills in the details for a placeholder employee.
     * <p>
     * This method is called when a placeholder employee (created with just an ID) needs to be
     * populated with full information after their data is read from the CSV file.
     * </p>
     *
     * @param firstName the employee's first name
     * @param lastName the employee's last name
     * @param salary the employee's annual salary
     * @param managerId the ID of the employee's direct manager, or null if this is the CEO
     */
    public void setDetails(String firstName, String lastName, double salary, String managerId) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
        this.managerId = managerId;
    }

    /**
     * Returns the unique identifier of this employee.
     *
     * @return the employee ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the first name of this employee.
     *
     * @return the employee's first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the last name of this employee.
     *
     * @return the employee's last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Returns the annual salary of this employee.
     *
     * @return the employee's salary
     */
    public double getSalary() {
        return salary;
    }

    /**
     * Returns the ID of this employee's direct manager.
     *
     * @return the manager's ID, or null if this employee is the CEO
     */
    public String getManagerId() {
        return managerId;
    }

    /**
     * Returns the list of direct subordinates reporting to this employee.
     *
     * @return an unmodifiable view of the subordinates list
     */
    public List<Employee> getSubordinates() {
        return subordinates;
    }

    /**
     * Adds a subordinate to this employee and updates the subordinate salary sum.
     * <p>
     * This method maintains a running total of subordinate salaries for efficient
     * average salary calculations.
     * </p>
     *
     * @param employee the subordinate employee to add
     */
    public void addSubordinate(Employee employee) {
        subordinates.add(employee);
        subordinateSalarySum += employee.getSalary();
    }
    
    /**
     * Returns the sum of all direct subordinates' salaries.
     *
     * @return the total salary of all direct subordinates
     */
    public double getSubordinateSalarySum() {
        return subordinateSalarySum;
    }
    
    /**
     * Calculates and returns the average salary of direct subordinates.
     *
     * @return the average subordinate salary, or 0 if there are no subordinates
     */
    public double getAverageSubordinateSalary() {
        return subordinates.isEmpty() ? 0 : subordinateSalarySum / subordinates.size();
    }

    /**
     * Checks if this employee is a manager (has at least one subordinate).
     *
     * @return true if this employee has subordinates, false otherwise
     */
    public boolean isManager() {
        return !subordinates.isEmpty();
    }

    /**
     * Returns the full name of this employee (first name + last name).
     *
     * @return the employee's full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
