package com.bigcompany;

import java.io.IOException;

/**
 * Main entry point for the Organization Analysis application.
 * <p>
 * This application reads employee data from a CSV file and analyzes the organization
 * structure to identify potential issues with manager salaries and reporting lines.
 * </p>
 *
 * @author Julian Suarez
 * @version 1.0
 */
public class Main {
    /**
     * Main method to run the organizational analysis.
     * <p>
     *
     * @param args command line arguments, expects exactly one argument: the path to the CSV file
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Missing CSV file parameter.");
            System.exit(1);
        }

        String filePath = args[0];
        
        try {
            Organization organization = Organization.fromCsv(filePath);
            organization.analyze();
            
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            System.exit(1);
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error analyzing data: " + e.getMessage());
            System.exit(1);
        }
    }
}
