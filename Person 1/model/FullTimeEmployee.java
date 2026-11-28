package model;

/** Employee paid a fixed basic salary plus a bonus. */
public class FullTimeEmployee extends Employee {
    private static final long serialVersionUID = 1L;

    private double basicSalary;
    private double bonus;

    public FullTimeEmployee(int id, String fullName, int age, String position,
                            Department department, double basicSalary, double bonus) {
        super(id, fullName, age, position, department);
        this.basicSalary = basicSalary;
        this.bonus = bonus;
    }

    public double getBasicSalary() { return basicSalary; }
    public double getBonus() { return bonus; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    public void setBonus(double bonus) { this.bonus = bonus; }

    @Override
    public double calculateSalary() {
        return basicSalary + bonus;
    }

    @Override
    public String getEmployeeType() {
        return EmployeeType.FULL_TIME.getDisplayName();
    }
}
