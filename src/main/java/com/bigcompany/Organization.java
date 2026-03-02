package com.bigcompany;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents an organizational structure and provides analysis capabilities.
 * <p>
 * This class reads employee data from a CSV file, builds the organizational hierarchy,
 * and analyzes the structure for potential issues including:
 * </p>
 * <ul>
 *   <li>Managers earning less than 20% more than their subordinates' average salary</li>
 *   <li>Managers earning more than 50% more than their subordinates' average salary</li>
 *   <li>Employees with more than 4 reporting levels between them and the CEO</li>
 * </ul>
 *
 * @author Julian Suarez
 * @version 1.0
 */
public class Organization {
    /** Minimum salary premium a manager should earn above subordinates' average (20%) */
    private static final double MIN_MANAGER_PREMIUM = 0.20;
    
    /** Maximum salary premium a manager should earn above subordinates' average (50%) */
    private static final double MAX_MANAGER_PREMIUM = 0.50;
    
    /** Maximum number of reporting levels allowed between an employee and the CEO */
    private static final int MAX_REPORTING_LEVELS = 4;

    /** Map of all employees indexed by their ID */
    private final Map<String, Employee> employees;
    
    /** Reference to the CEO (employee with no manager) */
    private final Employee ceo;

    /**
     * Private constructor to create an Organization instance.
     * <p>
     * Use {@link #fromCsv(String)} to create an Organization from a CSV file.
     * </p>
     *
     * @param employees map of all employees indexed by ID
     * @param ceo the CEO employee
     */
    private Organization(Map<String, Employee> employees, Employee ceo) {
        this.employees = employees;
        this.ceo = ceo;
    }

    /**
     * Creates an Organization by reading employee data from a CSV file.
     * <p>
     * The CSV file must have the following format:
     * </p>
     * <pre>
     * Id,firstName,lastName,salary,managerId
     * 123,Joe,Doe,60000,
     * 124,Martin,Chekov,45000,123
     * </pre>
     * <p>
     * The method builds the organizational hierarchy in a single pass by creating
     * placeholder employees for managers referenced before they appear in the file.
     * </p>
     *
     * @param filePath the path to the CSV file containing employee data
     * @return a new Organization instance with the complete hierarchy
     * @throws IOException if there's an error reading the file
     * @throws IllegalStateException if no CEO is found (no employee without a manager)
     * @throws IllegalArgumentException if any employee has a negative salary
     * @throws NumberFormatException if salary values cannot be parsed
     */
    public static Organization fromCsv(String filePath) throws IOException {
        Map<String, Employee> employees = new HashMap<>();
        Employee ceo = null;
        int number_of_employees = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            // Skip header
            String line = reader.readLine();
            
            while ((line = reader.readLine()) != null) {
                number_of_employees++;
                String[] parts = line.split(",");
                String id = parts[0].trim();
                String firstName = parts[1].trim();
                String lastName = parts[2].trim();
                double salary = Double.parseDouble(parts[3].trim());
                String managerId = parts.length > 4 && !parts[4].trim().isEmpty() ? parts[4].trim() : null;
                
                // Validate salary
                if (salary < 0) {
                    throw new IllegalArgumentException(
                        String.format("Employee '%s %s' (ID: %s) has a negative salary: %.2f", 
                            firstName, lastName, id, salary));
                }
                
                // Get or create employee
                Employee employee = employees.get(id);
                if (employee == null) {
                    employee = new Employee(id, firstName, lastName, salary, managerId);
                    employees.put(id, employee);
                } else {
                    // Fill in details for placeholder
                    employee.setDetails(firstName, lastName, salary, managerId);
                }
                
                // Identify CEO (employee with no manager)
                if (managerId == null) {
                    // Organization can only have one CEO
                    if (ceo != null) {
                        throw new IllegalArgumentException("Invalid input: an organization cannot have more than one CEO.");
                    }
                    ceo = employee;
                }
                
                // Build hierarchy: get or create manager
                if (managerId != null) {
                    Employee manager = employees.get(managerId);
                    if (manager == null) {
                        // Create placeholder manager
                        manager = new Employee(managerId);
                        employees.put(managerId, manager);
                    }
                    manager.addSubordinate(employee);
                }
            }
        }
        
        if (ceo == null) {
            throw new IllegalStateException("No CEO found in organization. Every organization must have exactly one employee with no manager.");
        }
        if (employees.size() != number_of_employees) {
            throw new IllegalStateException("An employee has a manager that is not part of the list.  Organization tree is not well formed.");
        }
        
        return new Organization(employees, ceo);
    }

    /**
     * Analyzes the organizational structure and prints issues to standard output.
     * <p>
     * This method performs a single depth first search traversal starting from the CEO
     * to identify:
     * </p>
     * <ul>
     *   <li>Managers whose salaries are outside the acceptable range (20-50% above subordinates' average)</li>
     *   <li>Employees with more than 4 reporting levels to the CEO</li>
     * </ul>
     * <p>
     * Results are printed to System.out in a formatted report.
     * </p>
     *
     * @throws IllegalStateException if an employee is referenced as a manager but not found in the employee list
     */
    public void analyze() {
        System.out.println("=== Organization Analysis ===\n");
        // Store salaries and reporting line issues to later print those
        List<String> salaryIssues = new ArrayList<>();
        List<String> reportingIssues = new ArrayList<>();
        
        analyzeDFS(ceo, 0, salaryIssues, reportingIssues);
        
        printIssues("Manager Salary Analysis", salaryIssues);
        printIssues("Reporting Line Analysis", reportingIssues);
    }

    /**
     * Performs depth first search traversal to analyze the organizational structure.
     * <p>
     * This method recursively traverses the organization tree, checking each employee for:
     * </p>
     * <ul>
     *   <li>Complete employee data (validates placeholder employees were filled in)</li>
     *   <li>Reporting line depth violations</li>
     *   <li>Manager salary constraint violations</li>
     * </ul>
     *
     * @param employee the current employee being analyzed
     * @param depth the current depth in the organizational hierarchy (0 for CEO)
     * @param salaryIssues list to collect salary-related issues
     * @param reportingIssues list to collect reporting line issues
     * @throws IllegalStateException if the employee has incomplete data (placeholder not filled)
     */
    private void analyzeDFS(Employee employee, int depth, List<String> salaryIssues, List<String> reportingIssues) {
        // Check reporting line depth
        if (depth > MAX_REPORTING_LEVELS) {
            int excess = depth - MAX_REPORTING_LEVELS;
            reportingIssues.add(String.format("%s has a reporting line that is too long by %d level(s)", 
                employee.getFullName(), excess));
        }

        // Check manager salary constraints
        if (employee.isManager()) {
            double avgSubordinateSalary = employee.getAverageSubordinateSalary();
            double minExpectedSalary = avgSubordinateSalary * (1 + MIN_MANAGER_PREMIUM);
            double maxExpectedSalary = avgSubordinateSalary * (1 + MAX_MANAGER_PREMIUM);

            if (employee.getSalary() < minExpectedSalary) {
                double shortfall = minExpectedSalary - employee.getSalary();
                salaryIssues.add(String.format("%s earns less than they should by %.2f", 
                    employee.getFullName(), shortfall));
            } else if (employee.getSalary() > maxExpectedSalary) {
                double excess = employee.getSalary() - maxExpectedSalary;
                salaryIssues.add(String.format("%s earns more than they should by %.2f", 
                    employee.getFullName(), excess));
            }
        }

        // Recursively process all subordinates
        for (Employee subordinate : employee.getSubordinates()) {
            analyzeDFS(subordinate, depth + 1, salaryIssues, reportingIssues);
        }
    }

    /**
     * Prints a formatted section of issues to standard output.
     *
     * @param title the section title to display
     * @param issues the collection of issue messages to print
     */
    private void printIssues(String title, Iterable<String> issues) {
        System.out.println("--- " + title + " ---");
        boolean hasIssues = false;
        for (String issue : issues) {
            System.out.println(issue);
            hasIssues = true;
        }
        if (!hasIssues) {
            System.out.println("No issues found.");
        }
        System.out.println();
    }

    /**
     * Returns the map of all employees in the organization.
     *
     * @return a map of employees indexed by their ID
     */
    public Map<String, Employee> getEmployees() {
        return employees;
    }

    /**
     * Returns the CEO of the organization.
     *
     * @return the CEO employee (employee with no manager)
     */
    public Employee getCeo() {
        return ceo;
    }
}
