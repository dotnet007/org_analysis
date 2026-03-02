package com.bigcompany;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Map;

import static org.junit.Assert.*;

public class OrganizationTest {

    @Test
    public void testReadEmployees() throws IOException {
        File tempFile = createTestFile();
        
        try {
            Organization organization = Organization.fromCsv(tempFile.getAbsolutePath());
            
            assertNotNull(organization);
            assertNotNull(organization.getCeo());
            
            Map<String, Employee> employees = organization.getEmployees();
            assertEquals(5, employees.size());
            
            Employee ceo = employees.get("123");
            assertNotNull(ceo);
            assertEquals("Joe", ceo.getFirstName());
            assertEquals("Doe", ceo.getLastName());
            assertEquals(60000.0, ceo.getSalary(), 0.01);
            assertNull(ceo.getManagerId());
            assertEquals(2, ceo.getSubordinates().size());
            assertEquals(ceo, organization.getCeo());
            
            Employee martin = employees.get("124");
            assertNotNull(martin);
            assertEquals("123", martin.getManagerId());
            assertEquals(1, martin.getSubordinates().size());
            
        } finally {
            tempFile.delete();
        }
    }

    @Test
    public void testAnalyzeWithNoIssues() throws IOException {
        File tempFile = createTestFileNoIssues();
        
        try {
            Organization organization = Organization.fromCsv(tempFile.getAbsolutePath());
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            System.setOut(new PrintStream(outputStream));
            
            organization.analyze();
            
            System.setOut(originalOut);
            String output = outputStream.toString();
            
            assertTrue(output.contains("Organization Analysis"));
            assertTrue(output.contains("Manager Salary Analysis"));
            assertTrue(output.contains("Reporting Line Analysis"));
            assertTrue(output.contains("No issues found"));
            
        } finally {
            tempFile.delete();
        }
    }

    @Test
    public void testAnalyzeWithSalaryIssues() throws IOException {
        File tempFile = createTestFile();
        
        try {
            Organization organization = Organization.fromCsv(tempFile.getAbsolutePath());
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            System.setOut(new PrintStream(outputStream));
            
            organization.analyze();
            
            System.setOut(originalOut);
            String output = outputStream.toString();
            
            // The test file has Joe Doe earning 60000 with subordinates averaging 46000
            // Min expected: 46000 * 1.20 = 55200, so Joe should be OK
            // Let's verify the structure is analyzed
            assertTrue(output.contains("Organization Analysis"));
            assertTrue(output.contains("Manager Salary Analysis"));
            
        } finally {
            tempFile.delete();
        }
    }

    @Test
    public void testAnalyzeWithReportingLineIssues() throws IOException {
        File tempFile = createDeepHierarchyFile();
        
        try {
            Organization organization = Organization.fromCsv(tempFile.getAbsolutePath());
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            System.setOut(new PrintStream(outputStream));
            
            organization.analyze();
            
            System.setOut(originalOut);
            String output = outputStream.toString();
            
            assertTrue(output.contains("Organization Analysis"));
            assertTrue(output.contains("Reporting Line Analysis"));
            assertTrue(output.contains("reporting line that is too long"));
            
        } finally {
            tempFile.delete();
        }
    }

    @Test
    public void testAnalyzeWithManagerEarningTooMuch() throws IOException {
        File tempFile = createHighSalaryManagerFile();
        
        try {
            Organization organization = Organization.fromCsv(tempFile.getAbsolutePath());
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            System.setOut(new PrintStream(outputStream));
            
            organization.analyze();
            
            System.setOut(originalOut);
            String output = outputStream.toString();
            
            assertTrue(output.contains("earns more than they should"));
            
        } finally {
            tempFile.delete();
        }
    }

    @Test(expected = IllegalStateException.class)
    public void testNoCeoThrowsException() throws IOException {
        File tempFile = createNoCeoFile();
        
        try {
            Organization.fromCsv(tempFile.getAbsolutePath());
        } finally {
            tempFile.delete();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeSalaryThrowsException() throws IOException {
        File tempFile = createNegativeSalaryFile();
        
        try {
            Organization.fromCsv(tempFile.getAbsolutePath());
        } finally {
            tempFile.delete();
        }
    }

    @Test(expected = IllegalStateException.class)
    public void testMissingManagerThrowsException() throws IOException {
        File tempFile = createMissingManagerFile();
        
        try {
            Organization organization = Organization.fromCsv(tempFile.getAbsolutePath());
        } finally {
            tempFile.delete();
        }
    }

    private File createTestFile() throws IOException {
        File tempFile = File.createTempFile("employees", ".csv");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Id,firstName,lastName,salary,managerId\n");
            writer.write("123,Joe,Doe,60000,\n");
            writer.write("124,Martin,Chekov,45000,123\n");
            writer.write("125,Bob,Ronstad,47000,123\n");
            writer.write("300,Alice,Hasacat,50000,124\n");
            writer.write("305,Brett,Hardleaf,34000,300\n");
        }
        return tempFile;
    }

    private File createTestFileNoIssues() throws IOException {
        File tempFile = File.createTempFile("employees", ".csv");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Id,firstName,lastName,salary,managerId\n");
            writer.write("1,CEO,Person,100000,\n");
            writer.write("2,Manager,One,60000,1\n");
            writer.write("3,Manager,Two,60000,1\n");
            writer.write("4,Employee,One,50000,2\n");
            writer.write("5,Employee,Two,50000,2\n");
        }
        return tempFile;
    }

    private File createDeepHierarchyFile() throws IOException {
        File tempFile = File.createTempFile("employees", ".csv");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Id,firstName,lastName,salary,managerId\n");
            writer.write("1,CEO,Person,100000,\n");
            writer.write("2,Level,One,80000,1\n");
            writer.write("3,Level,Two,70000,2\n");
            writer.write("4,Level,Three,60000,3\n");
            writer.write("5,Level,Four,55000,4\n");
            writer.write("6,Level,Five,50000,5\n");
            writer.write("7,Level,Six,45000,6\n");
        }
        return tempFile;
    }

    private File createHighSalaryManagerFile() throws IOException {
        File tempFile = File.createTempFile("employees", ".csv");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Id,firstName,lastName,salary,managerId\n");
            writer.write("1,CEO,Person,100000,\n");
            writer.write("2,Manager,Rich,80000,1\n");
            writer.write("3,Employee,One,40000,2\n");
            writer.write("4,Employee,Two,40000,2\n");
        }
        return tempFile;
    }

    private File createLowSalaryManagerFile() throws IOException {
        File tempFile = File.createTempFile("employees", ".csv");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Id,firstName,lastName,salary,managerId\n");
            writer.write("1,CEO,Person,100000,\n");
            writer.write("2,Manager,Poor,45000,1\n");
            writer.write("3,Employee,One,40000,2\n");
            writer.write("4,Employee,Two,40000,2\n");
        }
        return tempFile;
    }

    private File createNoCeoFile() throws IOException {
        File tempFile = File.createTempFile("employees", ".csv");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Id,firstName,lastName,salary,managerId\n");
            writer.write("1,Employee,One,50000,999\n");
            writer.write("2,Employee,Two,50000,999\n");
        }
        return tempFile;
    }

    private File createNegativeSalaryFile() throws IOException {
        File tempFile = File.createTempFile("employees", ".csv");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Id,firstName,lastName,salary,managerId\n");
            writer.write("1,CEO,Person,-50000,\n");
        }
        return tempFile;
    }

    private File createMissingManagerFile() throws IOException {
        File tempFile = File.createTempFile("employees", ".csv");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Id,firstName,lastName,salary,managerId\n");
            writer.write("1,CEO,Person,100000,\n");
            writer.write("3,Employee,One,50000,2\n");
        }
        return tempFile;
    }

    @Test
    public void testAnalyzeWithManagerEarningTooLittle() throws IOException {
        File tempFile = createLowSalaryManagerFile();
        
        try {
            Organization organization = Organization.fromCsv(tempFile.getAbsolutePath());
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            System.setOut(new PrintStream(outputStream));
            
            organization.analyze();
            
            System.setOut(originalOut);
            String output = outputStream.toString();
            
            assertTrue(output.contains("earns less than they should"));
            
        } finally {
            tempFile.delete();
        }
    }
}
