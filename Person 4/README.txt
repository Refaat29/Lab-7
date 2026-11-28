============================================================
 Lab 7 - Employee Management System (EMS)
============================================================

1. OVERVIEW
-----------
A Java Swing desktop application for managing employees and
departments. Employees are either Full-Time or Part-Time, and the
data is saved to files so it is kept between runs.

Main features:
  - Login screen (single administrator account)
  - Add employee (Full-Time or Part-Time)
  - View all employees in a table
  - Search employees by ID or by Department
  - Update and delete an existing employee
  - Add and delete departments
  - Data stored with Java serialization (data/ folder)


2. REQUIREMENTS
---------------
  - JDK 8 or newer


3. HOW TO RUN
-------------
Windows:
  Double-click run.bat (or run it from a terminal in the project
  folder). The script compiles all .java files into the "out" folder
  and starts the application at the Main class.

IDE (IntelliJ / Eclipse / NetBeans / VS Code):
  Import the whole project folder as one Java project and run the
  Main class.

Manual:
  javac -encoding UTF-8 -d out <all .java files>
  java -cp out Main


4. LOGIN
--------
  Username: admin
  Password: admin123


5. DATA FILES
-------------
The application creates a "data" folder on first run:
  data/employees.dat    - serialized list of employees
  data/departments.dat  - serialized list of departments

On the first run, five default departments are created:
IT, Human Resources, Finance, Marketing, Sales.

A department cannot be deleted while employees still belong to it.


6. PROJECT STRUCTURE
--------------------
Package model (data classes, all Serializable)
  Department, Employee (abstract), FullTimeEmployee,
  PartTimeEmployee, EmployeeType (enum)

Package service (business logic)
  AuthService, Validator, ValidationException,
  EmployeeManager, DepartmentManager

Package io (file handling)
  FileHandler

Package gui (Swing screens, no business logic)
  LoginFrame, MainFrame, AddEmployeePanel, ViewEmployeesPanel,
  SearchUpdatePanel, DepartmentPanel, EmployeeTableModel

Main (default package)
  Application entry point: creates FileHandler and the managers,
  loads the data, then opens LoginFrame.

Design rules used in the project:
  - All attributes are private.
  - Validation failures are reported by throwing ValidationException.
  - File failures are reported by throwing IOException; the GUI
    catches them and shows a JOptionPane message.
  - GUI panels receive their managers through the constructor.
  - Salary: Full-Time = basicSalary + bonus,
            Part-Time = hourlyRate * hoursWorked.


7. TEAM WORK
------------
Person 1 : Model classes, Login, MainFrame, Main
Person 2 : Validator, ValidationException, EmployeeManager (add and
           validation), DepartmentManager, AddEmployeePanel
Person 3 : FileHandler, EmployeeTableModel, ViewEmployeesPanel,
           DepartmentPanel
Person 4 : Search / Update / Delete and documentation (see below)


8. PERSON 4 - SEARCH / UPDATE / DELETE
--------------------------------------
Branch: feature/search-update-docs

EmployeeManager (service package):
  - findById(int id)                      returns null if not found
  - searchByDepartment(String name)       case-insensitive
  - searchByName(String name)             case-insensitive, partial match
  - updateEmployee(int oldId, Employee)   validates, replaces the
                                          employee, saves to file, and
                                          restores the old data if
                                          saving fails
  - deleteEmployee(int id)                removes the employee and saves

SearchUpdatePanel (gui package):
  - Search by "ID" or "Department" (department search is
    case-insensitive). "Show All" lists every employee.
  - Selecting a row loads the employee into the editable form.
  - Update: validates the fields through Validator, then calls
    EmployeeManager.updateEmployee. The employee type
    (Full-Time / Part-Time) is locked while editing.
  - Delete: asks for confirmation with JOptionPane before calling
    EmployeeManager.deleteEmployee.
  - If no employee is selected, a warning message is shown.
  - ValidationException and IOException are caught and shown in a
    JOptionPane message.

Documentation:
  - UML diagrams (Mermaid): class diagrams, use case, and sequence
    diagrams for login, add employee, and search/update/delete.
  - Person 1 UML source: Person 1/uml/person1.puml


9. GIT WORKFLOW
---------------
  - Run "git pull origin main" before starting work each day.
  - Do not push directly to main; open a Pull Request and have
    another team member review it.
  - Use small commits with clear messages.
  - Merge order: Person 1, then Person 2 and Person 3, then Person 4.
