package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import service.AuthService;
import service.DepartmentManager;
import service.EmployeeManager;

/** Login window for the employee management system. */
public class LoginFrame extends JFrame {
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JButton exitButton;
    private final AuthService authService;
    private final EmployeeManager employeeManager;
    private final DepartmentManager departmentManager;

    public LoginFrame(AuthService authService, EmployeeManager employeeManager,
                      DepartmentManager departmentManager) {
        super("Employee Management System | Sign in");
        if (authService == null || employeeManager == null || departmentManager == null) {
            throw new IllegalArgumentException("Login services and managers are required.");
        }
        this.authService = authService;
        this.employeeManager = employeeManager;
        this.departmentManager = departmentManager;
        this.usernameField = new JTextField(22);
        this.passwordField = new JPasswordField(22);
        this.loginButton = new JButton("Sign in");
        this.exitButton = new JButton("Exit");

        buildUi();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(440, 390));
        setSize(500, 430);
        setLocationRelativeTo(null);
    }

    private void buildUi() {
        Color navy = new Color(25, 39, 65);
        Color muted = new Color(94, 108, 130);
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(new Color(245, 247, 251));
        page.setBorder(BorderFactory.createEmptyBorder(28, 38, 30, 38));

        JLabel title = new JLabel("Employee Management", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 23));
        title.setForeground(navy);
        JLabel subtitle = new JLabel("Sign in to manage your team", SwingConstants.CENTER);
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        subtitle.setForeground(muted);
        JPanel heading = new JPanel(new BorderLayout(0, 6));
        heading.setOpaque(false);
        heading.add(title, BorderLayout.CENTER);
        heading.add(subtitle, BorderLayout.SOUTH);
        page.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(10, 0, 5, 0);
        form.add(label("Username", navy), c);
        c.gridy++;
        c.insets = new Insets(0, 0, 12, 0);
        form.add(usernameField, c);
        c.gridy++;
        c.insets = new Insets(0, 0, 5, 0);
        form.add(label("Password", navy), c);
        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(passwordField, c);
        c.gridy++;
        c.insets = new Insets(18, 0, 0, 0);
        JPanel buttons = new JPanel(new BorderLayout(10, 0));
        buttons.setOpaque(false);
        loginButton.setBackground(navy);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        buttons.add(loginButton, BorderLayout.CENTER);
        buttons.add(exitButton, BorderLayout.EAST);
        form.add(buttons, c);
        page.add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel("Default account: admin", SwingConstants.CENTER);
        hint.setForeground(muted);
        hint.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        page.add(hint, BorderLayout.SOUTH);
        setContentPane(page);

        loginButton.addActionListener(event -> handleLogin());
        passwordField.addActionListener(event -> handleLogin());
        exitButton.addActionListener(event -> dispose());
        getRootPane().setDefaultButton(loginButton);
    }

    private JLabel label(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        return label;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        boolean accepted = authService.login(username, password);
        Arrays.fill(passwordChars, '\0');
        passwordField.setText("");

        if (!accepted) {
            JOptionPane.showMessageDialog(this, "The username or password is incorrect.",
                    "Sign-in failed", JOptionPane.ERROR_MESSAGE);
            passwordField.requestFocusInWindow();
            return;
        }

        MainFrame mainFrame = new MainFrame(employeeManager, departmentManager);
        mainFrame.setVisible(true);
        dispose();
    }
}
