package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import model.Department;
import model.Employee;
import model.FullTimeEmployee;
import model.PartTimeEmployee;
import service.DepartmentManager;
import service.EmployeeManager;
import service.ValidationException;
import service.Validator;

public class SearchUpdatePanel extends JPanel {

    private final EmployeeManager employeeManager;
    private final DepartmentManager departmentManager;

    // search area
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo; // "ID" / "Department"
    private JTable resultTable;
    private EmployeeTableModel tableModel;

    
    private JTextField idField, nameField, ageField, positionField;
    private JComboBox<Department> departmentCombo;
    private JComboBox<String> typeCombo;
    private JTextField basicSalaryField, bonusField;      // Full-Time
    private JTextField hourlyRateField, hoursWorkedField; // Part-Time

    public SearchUpdatePanel(EmployeeManager employeeManager,
                             DepartmentManager departmentManager) {
        this.employeeManager = employeeManager;
        this.departmentManager = departmentManager;
        buildUi();
        refreshTable();
    }

    // ------------------------------------------------------------ UI
    private void buildUi() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---- top: search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchTypeCombo = new JComboBox<>(new String[] {"ID", "Department"});
        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        add(searchPanel, BorderLayout.NORTH);

        // ---- center: results table
        tableModel = new EmployeeTableModel(new ArrayList<Employee>());
        resultTable = new JTable(tableModel);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(resultTable), BorderLayout.CENTER);

        // ---- bottom: form + buttons
        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Employee Details"));

        idField = new JTextField();
        nameField = new JTextField();
        ageField = new JTextField();
        positionField = new JTextField();
        departmentCombo = new JComboBox<>();
        typeCombo = new JComboBox<>(new String[] {"Full-Time", "Part-Time"});
        typeCombo.setEnabled(false); // the type of an existing employee is not changed
        basicSalaryField = new JTextField();
        bonusField = new JTextField();
        hourlyRateField = new JTextField();
        hoursWorkedField = new JTextField();

        form.add(new JLabel("ID:"));            form.add(idField);
        form.add(new JLabel("Full Name:"));     form.add(nameField);
        form.add(new JLabel("Age:"));           form.add(ageField);
        form.add(new JLabel("Position:"));      form.add(positionField);
        form.add(new JLabel("Department:"));    form.add(departmentCombo);
        form.add(new JLabel("Type:"));          form.add(typeCombo);
        form.add(new JLabel("Basic Salary:"));  form.add(basicSalaryField);
        form.add(new JLabel("Bonus:"));         form.add(bonusField);
        form.add(new JLabel("Hourly Rate:"));   form.add(hourlyRateField);
        form.add(new JLabel("Hours Worked:"));  form.add(hoursWorkedField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        updateVisibleSalaryFields();

        // ---- listeners
        searchButton.addActionListener(e -> handleSearch());
        showAllButton.addActionListener(e -> refreshTable());
        updateButton.addActionListener(e -> handleUpdate());
        deleteButton.addActionListener(e -> handleDelete());
        clearButton.addActionListener(e -> clearForm());
        resultTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedEmployeeIntoForm();
            }
        });
    }

    /** Enables only the salary fields relevant to the current type. */
    private void updateVisibleSalaryFields() {
        boolean fullTime = "Full-Time".equals(typeCombo.getSelectedItem());
        basicSalaryField.setEnabled(fullTime);
        bonusField.setEnabled(fullTime);
        hourlyRateField.setEnabled(!fullTime);
        hoursWorkedField.setEnabled(!fullTime);
    }

    // ------------------------------------------------------------ actions
    private void handleSearch() {
        String text = searchField.getText().trim();
        String type = (String) searchTypeCombo.getSelectedItem();
        try {
            List<Employee> results = new ArrayList<>();
            if ("ID".equals(type)) {
                int id = Validator.parseId(text); // throws ValidationException
                Employee found = employeeManager.findById(id);
                if (found != null) {
                    results.add(found);
                }
            } else {
                Validator.requireNotEmpty(text, "Department name");
                results = employeeManager.searchByDepartment(text);
            }
            tableModel.setEmployees(results);
            clearForm();
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No employees found.",
                        "Search", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void loadSelectedEmployeeIntoForm() {
        int row = resultTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        Employee emp = tableModel.getEmployeeAt(row);
        idField.setText(String.valueOf(emp.getId()));
        nameField.setText(emp.getFullName());
        ageField.setText(String.valueOf(emp.getAge()));
        positionField.setText(emp.getPosition());
        selectDepartment(emp.getDepartment());
        typeCombo.setSelectedItem(emp.getEmployeeType());

        basicSalaryField.setText("");
        bonusField.setText("");
        hourlyRateField.setText("");
        hoursWorkedField.setText("");
        if (emp instanceof FullTimeEmployee) {
            FullTimeEmployee ft = (FullTimeEmployee) emp;
            basicSalaryField.setText(String.valueOf(ft.getBasicSalary()));
            bonusField.setText(String.valueOf(ft.getBonus()));
        } else if (emp instanceof PartTimeEmployee) {
            PartTimeEmployee pt = (PartTimeEmployee) emp;
            hourlyRateField.setText(String.valueOf(pt.getHourlyRate()));
            hoursWorkedField.setText(String.valueOf(pt.getHoursWorked()));
        }
        updateVisibleSalaryFields();
    }

    private void handleUpdate() {
        int row = resultTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int oldId = tableModel.getEmployeeAt(row).getId();
        try {
            int id = Validator.parseId(idField.getText().trim());
            Validator.requireNotEmpty(nameField.getText(), "Full name");
            int age = Validator.parseAge(ageField.getText().trim());
            Validator.requireNotEmpty(positionField.getText(), "Position");
            Department dept = (Department) departmentCombo.getSelectedItem();
            Validator.validateDepartment(dept);
            String type = (String) typeCombo.getSelectedItem();
            Validator.validateEmployeeType(type);

            String name = nameField.getText().trim();
            String position = positionField.getText().trim();
            Employee updated;
            if ("Full-Time".equals(type)) {
                double basic = Validator.parseNonNegativeDouble(
                        basicSalaryField.getText().trim(), "Basic salary");
                double bonus = Validator.parseNonNegativeDouble(
                        bonusField.getText().trim(), "Bonus");
                updated = new FullTimeEmployee(id, name, age, position, dept, basic, bonus);
            } else {
                double rate = Validator.parseNonNegativeDouble(
                        hourlyRateField.getText().trim(), "Hourly rate");
                double hours = Validator.parseNonNegativeDouble(
                        hoursWorkedField.getText().trim(), "Hours worked");
                updated = new PartTimeEmployee(id, name, age, position, dept, rate, hours);
            }

            employeeManager.updateEmployee(oldId, updated);
            JOptionPane.showMessageDialog(this, "Employee updated successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        } catch (IOException ex) {
            showError("File error: " + ex.getMessage());
        }
    }

    private void handleDelete() {
        int row = resultTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Employee emp = tableModel.getEmployeeAt(row);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete employee \"" + emp.getFullName() + "\" (ID " + emp.getId() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            employeeManager.deleteEmployee(emp.getId());
            JOptionPane.showMessageDialog(this, "Employee deleted successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        } catch (IOException ex) {
            showError("File error: " + ex.getMessage());
        }
    }

    /** Reloads all employees into the table and refreshes the department list. */
    public void refreshTable() {
        refreshDepartments();
        tableModel.setEmployees(employeeManager.getAllEmployees());
        clearForm();
    }

    // ------------------------------------------------------------ helpers
    private void refreshDepartments() {
        departmentCombo.removeAllItems();
        for (Department d : departmentManager.getAllDepartments()) {
            departmentCombo.addItem(d);
        }
    }

    private void selectDepartment(Department department) {
        if (department == null) {
            return;
        }
        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
            if (departmentCombo.getItemAt(i).getId() == department.getId()) {
                departmentCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        resultTable.clearSelection();
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        positionField.setText("");
        basicSalaryField.setText("");
        bonusField.setText("");
        hourlyRateField.setText("");
        hoursWorkedField.setText("");
        if (departmentCombo.getItemCount() > 0) {
            departmentCombo.setSelectedIndex(0);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}