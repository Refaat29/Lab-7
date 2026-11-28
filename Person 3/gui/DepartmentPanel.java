package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Department;
import service.DepartmentManager;
import service.ValidationException;

public class DepartmentPanel extends JPanel {
    private JTextField idField;
    private JTextField nameField;
    private JTable departmentTable;
    private DefaultTableModel tableModel;
    private DepartmentManager departmentManager;

    public DepartmentPanel(DepartmentManager departmentManager) {
        this.departmentManager = departmentManager;
        setLayout(new BorderLayout());

        idField = new JTextField(8);
        nameField = new JTextField(12);

        JButton addButton = new JButton("Add");
        JButton deleteButton = new JButton("Delete");

        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Department ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(addButton);
        inputPanel.add(deleteButton);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Department Name"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        departmentTable = new JTable(tableModel);
        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(departmentTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> handleAddDepartment());
        deleteButton.addActionListener(e -> handleDeleteDepartment());

        refreshTable();
    }

    private void handleAddDepartment() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();

            departmentManager.addDepartment(id, name);

            idField.setText("");
            nameField.setText("");
            refreshTable();

            JOptionPane.showMessageDialog(this, "Department added successfully.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Department ID must be a number.");
        } catch (ValidationException | IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void handleDeleteDepartment() {
        int selectedRow = departmentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a department first.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Delete the selected department?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            departmentManager.deleteDepartment(id);
            refreshTable();
        } catch (ValidationException | IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public void refreshTable() {
        tableModel.setRowCount(0);

        List<Department> departments = departmentManager.getAllDepartments();

        for (Department department : departments) {
            tableModel.addRow(new Object[]{
                department.getId(),
                department.getName()
            });
        }
    }
}