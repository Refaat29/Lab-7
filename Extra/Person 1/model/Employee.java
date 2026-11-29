package model;

import java.io.Serializable;

/** Common employee data shared by full-time and part-time employees. */
public abstract class Employee implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String fullName;
    private int age;
    private String position;
    private Department department;

    public Employee(int id, String fullName, int age, String position, Department department) {
        this.id = id;
        this.fullName = fullName;
        this.age = age;
        this.position = position;
        this.department = department;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public int getAge() { return age; }
    public String getPosition() { return position; }
    public Department getDepartment() { return department; }

    public void setId(int id) { this.id = id; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setAge(int age) { this.age = age; }
    public void setPosition(String position) { this.position = position; }
    public void setDepartment(Department department) { this.department = department; }

    public abstract double calculateSalary();

    /** Returns the display label expected by the Swing forms and table. */
    public abstract String getEmployeeType();

    @Override
    public String toString() {
        return id + " - " + (fullName == null ? "" : fullName);
    }
}
