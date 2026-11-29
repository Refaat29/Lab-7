import java.io.IOException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import gui.LoginFrame;
import io.FileHandler;
import service.AuthService;
import service.DepartmentManager;
import service.EmployeeManager;

/** Application entry point. */
public class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                FileHandler fileHandler = new FileHandler();
                DepartmentManager departmentManager = new DepartmentManager(fileHandler);
                EmployeeManager employeeManager = new EmployeeManager(fileHandler);

                departmentManager.setEmployeeManager(employeeManager);
                employeeManager.setDepartmentManager(departmentManager);
                departmentManager.loadDepartments();
                employeeManager.loadEmployees();

                new LoginFrame(new AuthService(), employeeManager, departmentManager).setVisible(true);
            } catch (IOException | ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
                JOptionPane.showMessageDialog(null,
                        "The employee system could not start: " + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
