# Technical Coding Challenge

This repository contains the code to solve the technical challenge described in the PDF 'Code assignment 106 1(1).pdf'.
In this readme file you can find the solution design and then how to execute the code.

## Solution Design

### Architecture
![Architecture diagram](big_company_design.drawio.png)

The solution is based on an Organization Tree approach, where each employee can have subordinate children and also have one manager as parent (except the CEO). The tree approach allows quick search of employees, using Depth First Search (DFS) pattern and avoids complexity with multiple loops maintaining an O(n) during the analysis of salary and line reporting.

Additionally to easily access any employee data, a Hash Map table is used to store the reference of the Employee based by ID, this speeds up to O(1) the access to a specific Employee.

Each node of the tree has an Employee object with their basic data loaded from the file (id, name, lastname, salary and manager), but also the SubordinatesSalarySum (SSS), that allows to easily calculate the subordinates salary average (SSS/subordinates.size()) without requiring to loop all the subordinates each time, instead only modifying SSS when a new subordinate is added.

### Design Decisions

1. Tree approach to take advantage of complexity O(n) using DFS to analyze the salary and report line issues. This allow scalability when and organization have thousands or millions of employees.
2. Make the salary issues and report line issues in the same analysis to avoid multiple iterations of the organization tree.
3. 3 classes:

    3.1. Employee: Basic employee information, with access to parent manager, subordinates and SSS.
    
    3.2. Organization: Main class owning the employees Tree, the employees HashMap table, the CEO reference, and the methods to do the analysis of salary and reporting line issues.

    3.3. Main: Class to run the application.

### Assumptions
The implementation is based on the following assumptions:

1. The CSV file has always the same column structure.
2. The employees can be ordered or not, so cannot assume that the manager id was already added before reading the line.
3. There is no guarantee that the CEO is added.
4. There is no guarantee that the managerId is available in the list.
5. Code implementation easy to read but balanced with optimal execution and avoiding high complexity.

### Edge cases
The following edge cases were considered:

1. A CEO must exist in the CSV file.
2. Employee manager must exist in the CSV file.
3. Salary must be greater than zero.

### Documentation
Classes and members well documented, to allow easy readability and in the future possible to generate documentation with Javadoc.

### Improvements for the future (not implemented)
The following scenarios have been identified but not implemented to keep simplicity:

1. The Organization can have an Interface, that can be implemented to load from CSV file or in the future from another datasource like database.
2. Generate the documentation with Javadoc.

## How to Execute

### Requirements

- Java 17 or higher
- Maven 3.6 or higher

### Building

```bash
mvn clean package
```

### Running

```bash
java -cp target/organization-analysis-1.0.jar com.bigcompany.Main employees.csv
```

### Testing

```bash
mvn test
```

#### Manual testing
The following additional CSV files were created for manual testing:

1. employees_100.csv: 100 employees with salary issues but not reporting level issues.
2. employees_500_deep.csv: 500 employees with salary and reporting level issues.
3. employees_no_manager.csv: Short file with example of a manager not in the list.

### Sample Output

```
=== Organization Analysis ===

--- Manager Salary Analysis ---
Martin Chekov earns less than they should by 15000.00

--- Reporting Line Analysis ---
No issues found.
```
