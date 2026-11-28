package model;

/** Employee paid according to the hourly rate and hours worked. */
public class PartTimeEmployee extends Employee {
    private static final long serialVersionUID = 1L;

    private double hourlyRate;
    private double hoursWorked;

    public PartTimeEmployee(int id, String fullName, int age, String position,
                            Department department, double hourlyRate, double hoursWorked) {
        super(id, fullName, age, position, department);
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    public double getHourlyRate() { return hourlyRate; }
    public double getHoursWorked() { return hoursWorked; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
    public void setHoursWorked(double hoursWorked) { this.hoursWorked = hoursWorked; }

    @Override
    public double calculateSalary() {
        return hourlyRate * hoursWorked;
    }

    @Override
    public String getEmployeeType() {
        return EmployeeType.PART_TIME.getDisplayName();
    }
}
