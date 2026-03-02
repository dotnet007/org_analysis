package com.bigcompany;

import org.junit.Test;
import static org.junit.Assert.*;

public class EmployeeTest {

    @Test
    public void testEmployeeCreation() {
        Employee employee = new Employee("123", "John", "Doe", 50000, "456");
        
        assertEquals("123", employee.getId());
        assertEquals("John", employee.getFirstName());
        assertEquals("Doe", employee.getLastName());
        assertEquals(50000.0, employee.getSalary(), 0.01);
        assertEquals("456", employee.getManagerId());
        assertEquals("John Doe", employee.getFullName());
        assertFalse(employee.isManager());
    }

    @Test
    public void testEmployeeCreationWithoutManager() {
        Employee ceo = new Employee("1", "CEO", "Boss", 100000, null);
        
        assertEquals("1", ceo.getId());
        assertEquals("CEO", ceo.getFirstName());
        assertEquals("Boss", ceo.getLastName());
        assertEquals(100000.0, ceo.getSalary(), 0.01);
        assertNull(ceo.getManagerId());
        assertEquals("CEO Boss", ceo.getFullName());
        assertFalse(ceo.isManager());
    }

    @Test
    public void testPlaceholderEmployeeCreation() {
        Employee placeholder = new Employee("999");
        
        assertEquals("999", placeholder.getId());
        assertNull(placeholder.getFirstName());
        assertNull(placeholder.getLastName());
        assertEquals(0.0, placeholder.getSalary(), 0.01);
        assertNull(placeholder.getManagerId());
        assertFalse(placeholder.isManager());
    }

    @Test
    public void testSetDetails() {
        Employee placeholder = new Employee("999");
        
        placeholder.setDetails("Jane", "Smith", 75000, "100");
        
        assertEquals("999", placeholder.getId());
        assertEquals("Jane", placeholder.getFirstName());
        assertEquals("Smith", placeholder.getLastName());
        assertEquals(75000.0, placeholder.getSalary(), 0.01);
        assertEquals("100", placeholder.getManagerId());
        assertEquals("Jane Smith", placeholder.getFullName());
    }

    @Test
    public void testManagerWithSubordinates() {
        Employee manager = new Employee("1", "Manager", "Person", 60000, null);
        Employee subordinate = new Employee("2", "Sub", "Person", 40000, "1");
        
        manager.addSubordinate(subordinate);
        
        assertTrue(manager.isManager());
        assertEquals(1, manager.getSubordinates().size());
        assertEquals(subordinate, manager.getSubordinates().get(0));
    }

    @Test
    public void testAddMultipleSubordinates() {
        Employee manager = new Employee("1", "Manager", "Person", 80000, null);
        Employee sub1 = new Employee("2", "Sub", "One", 50000, "1");
        Employee sub2 = new Employee("3", "Sub", "Two", 60000, "1");
        Employee sub3 = new Employee("4", "Sub", "Three", 55000, "1");
        
        manager.addSubordinate(sub1);
        manager.addSubordinate(sub2);
        manager.addSubordinate(sub3);
        
        assertTrue(manager.isManager());
        assertEquals(3, manager.getSubordinates().size());
        assertTrue(manager.getSubordinates().contains(sub1));
        assertTrue(manager.getSubordinates().contains(sub2));
        assertTrue(manager.getSubordinates().contains(sub3));
    }

    @Test
    public void testSubordinateSalarySumTracking() {
        Employee manager = new Employee("1", "Manager", "Person", 80000, null);
        Employee sub1 = new Employee("2", "Sub", "One", 50000, "1");
        Employee sub2 = new Employee("3", "Sub", "Two", 60000, "1");
        
        manager.addSubordinate(sub1);
        assertEquals(50000.0, manager.getSubordinateSalarySum(), 0.01);
        
        manager.addSubordinate(sub2);
        assertEquals(110000.0, manager.getSubordinateSalarySum(), 0.01);
    }

    @Test
    public void testAverageSubordinateSalary() {
        Employee manager = new Employee("1", "Manager", "Person", 80000, null);
        Employee sub1 = new Employee("2", "Sub", "One", 50000, "1");
        Employee sub2 = new Employee("3", "Sub", "Two", 60000, "1");
        Employee sub3 = new Employee("4", "Sub", "Three", 70000, "1");
        
        manager.addSubordinate(sub1);
        manager.addSubordinate(sub2);
        manager.addSubordinate(sub3);
        
        assertEquals(60000.0, manager.getAverageSubordinateSalary(), 0.01);
    }

    @Test
    public void testAverageSubordinateSalaryWithNoSubordinates() {
        Employee employee = new Employee("1", "Employee", "Person", 50000, "2");
        
        assertEquals(0.0, employee.getAverageSubordinateSalary(), 0.01);
    }

    @Test
    public void testGetSubordinatesReturnsEmptyList() {
        Employee employee = new Employee("1", "Employee", "Person", 50000, "2");
        
        assertNotNull(employee.getSubordinates());
        assertTrue(employee.getSubordinates().isEmpty());
        assertEquals(0, employee.getSubordinates().size());
    }

    @Test
    public void testIsManagerReturnsFalseForNewEmployee() {
        Employee employee = new Employee("1", "Employee", "Person", 50000, "2");
        
        assertFalse(employee.isManager());
    }

    @Test
    public void testIsManagerReturnsTrueAfterAddingSubordinate() {
        Employee manager = new Employee("1", "Manager", "Person", 60000, null);
        
        assertFalse(manager.isManager());
        
        Employee subordinate = new Employee("2", "Sub", "Person", 40000, "1");
        manager.addSubordinate(subordinate);
        
        assertTrue(manager.isManager());
    }

    @Test
    public void testFullNameConcatenation() {
        Employee employee = new Employee("1", "First", "Last", 50000, null);
        
        assertEquals("First Last", employee.getFullName());
    }

    @Test
    public void testGettersReturnCorrectValues() {
        Employee employee = new Employee("123", "Alice", "Wonder", 75000, "456");
        
        assertEquals("123", employee.getId());
        assertEquals("Alice", employee.getFirstName());
        assertEquals("Wonder", employee.getLastName());
        assertEquals(75000.0, employee.getSalary(), 0.01);
        assertEquals("456", employee.getManagerId());
    }
}
