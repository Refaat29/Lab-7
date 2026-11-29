package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import service.AuthService;
import service.DepartmentManager;
import service.EmployeeManager;

/** Main dashboard and navigation shell for the application. */
public class MainFrame extends JFrame {
    private static final String HOME = "HOME";
    private static final String ADD = "ADD";
    private static final String VIEW = "VIEW";
    private static final String SEARCH = "SEARCH";
    private static final String DEPARTMENTS = "DEPARTMENTS";

    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final EmployeeManager employeeManager;
    private final DepartmentManager departmentManager;
    private final JLabel pageTitle;
    private final JLabel employeeCount;
    private final JLabel departmentCount;
    private final ViewEmployeesPanel viewEmployeesPanel;
    private final AddEmployeePanel addEmployeePanel;
    private final SearchUpdatePanel searchUpdatePanel;
    private final DepartmentPanel departmentPanel;

    public MainFrame(EmployeeManager employeeManager, DepartmentManager departmentManager) {
        super("Employee Management System");
        if (employeeManager == null || departmentManager == null) {
            throw new IllegalArgumentException("Employee and department managers are required.");
        }
        this.employeeManager = employeeManager;
        this.departmentManager = departmentManager;
        this.cardLayout = new CardLayout();
        this.contentPanel = new JPanel(cardLayout);
        this.pageTitle = new JLabel("Dashboard");
        this.employeeCount = new JLabel("0", SwingConstants.CENTER);
        this.departmentCount = new JLabel("0", SwingConstants.CENTER);

        this.viewEmployeesPanel = new ViewEmployeesPanel(employeeManager);
        this.addEmployeePanel = new AddEmployeePanel(employeeManager, departmentManager);
        this.searchUpdatePanel = new SearchUpdatePanel(employeeManager, departmentManager);
        this.departmentPanel = new DepartmentPanel(departmentManager);
        buildUi();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1120, 720);
        setLocationRelativeTo(null);
        showPanel(HOME);
    }

    private void buildUi() {
        Color navy = new Color(25, 39, 65);
        Color background = new Color(245, 247, 251);
        setLayout(new BorderLayout());
        add(buildNavigation(navy), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(background);
        right.add(buildHeader(navy, background), BorderLayout.NORTH);

        contentPanel.setBackground(background);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        contentPanel.add(buildHome(navy, background), HOME);
        contentPanel.add(addEmployeePanel, ADD);
        contentPanel.add(viewEmployeesPanel, VIEW);
        contentPanel.add(searchUpdatePanel, SEARCH);
        contentPanel.add(departmentPanel, DEPARTMENTS);
        right.add(contentPanel, BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);
    }

    private JPanel buildNavigation(Color navy) {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(navy);
        nav.setPreferredSize(new Dimension(220, 0));
        nav.setBorder(BorderFactory.createEmptyBorder(22, 14, 16, 14));

        JLabel brand = new JLabel("EMS", SwingConstants.CENTER);
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 25));
        brand.setBorder(BorderFactory.createEmptyBorder(8, 0, 28, 0));
        nav.add(brand, BorderLayout.NORTH);

        JPanel links = new JPanel(new GridLayout(0, 1, 0, 8));
        links.setOpaque(false);
        links.add(navButton("Dashboard", HOME));
        links.add(navButton("Add employee", ADD));
        links.add(navButton("Employees", VIEW));
        links.add(navButton("Search / update", SEARCH));
        links.add(navButton("Departments", DEPARTMENTS));
        nav.add(links, BorderLayout.CENTER);

        JButton logout = new JButton("Log out");
        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(52, 68, 96));
        logout.setOpaque(false);
        logout.setContentAreaFilled(false);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 135, 160)),
                BorderFactory.createEmptyBorder(10, 13, 10, 13)));
        logout.addActionListener(event -> handleLogout());
        nav.add(logout, BorderLayout.SOUTH);
        return nav;
    }

    private JButton navButton(String text, String panelName) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(38, 54, 81));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 135, 160)),
                BorderFactory.createEmptyBorder(10, 13, 10, 9)));
        button.addActionListener(event -> showPanel(panelName));
        return button;
    }

    private JPanel buildHeader(Color navy, Color background) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(background);
        header.setBorder(BorderFactory.createEmptyBorder(22, 26, 14, 26));
        pageTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 21));
        pageTitle.setForeground(navy);
        header.add(pageTitle, BorderLayout.WEST);
        JLabel user = new JLabel("Signed in as admin");
        user.setForeground(new Color(94, 108, 130));
        header.add(user, BorderLayout.EAST);
        return header;
    }

    private JPanel buildHome(Color navy, Color background) {
        JPanel home = new JPanel(new BorderLayout(0, 20));
        home.setBackground(background);
        JLabel welcome = new JLabel("Welcome to your employee workspace");
        welcome.setForeground(navy);
        welcome.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 23));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(welcome, BorderLayout.NORTH);
        JLabel description = new JLabel("Manage employee records, salaries, and departments from one place.");
        description.setForeground(new Color(94, 108, 130));
        description.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        top.add(description, BorderLayout.CENTER);
        home.add(top, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 16, 0));
        cards.setOpaque(false);
        cards.add(summaryCard("Employees", employeeCount, navy));
        cards.add(summaryCard("Departments", departmentCount, new Color(23, 125, 112)));
        home.add(cards, BorderLayout.CENTER);

        JPanel quickActions = new JPanel(new GridLayout(1, 3, 12, 0));
        quickActions.setOpaque(false);
        quickActions.add(actionButton("Add an employee", ADD));
        quickActions.add(actionButton("View employees", VIEW));
        quickActions.add(actionButton("Manage departments", DEPARTMENTS));
        home.add(quickActions, BorderLayout.SOUTH);
        return home;
    }

    private JPanel summaryCard(String title, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 214, 222)),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));
        JLabel caption = new JLabel(title);
        caption.setForeground(new Color(94, 108, 130));
        value.setForeground(accent);
        value.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
        card.add(caption, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JButton actionButton(String text, String panelName) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(new Color(25, 39, 65));
        button.setFocusPainted(false);
        button.addActionListener(event -> showPanel(panelName));
        return button;
    }

    /** Displays a named section of the dashboard. */
    public void showPanel(String panelName) {
        String title;
        if (HOME.equals(panelName)) {
            title = "Dashboard";
            employeeCount.setText(String.valueOf(employeeManager.getAllEmployees().size()));
            departmentCount.setText(String.valueOf(departmentManager.getAllDepartments().size()));
        } else if (ADD.equals(panelName)) {
            title = "Add employee";
            addEmployeePanel.refreshDepartments();
        } else if (VIEW.equals(panelName)) {
            title = "Employees";
            viewEmployeesPanel.refreshTable();
        } else if (SEARCH.equals(panelName)) {
            title = "Search / update";
            searchUpdatePanel.refreshTable();
        } else if (DEPARTMENTS.equals(panelName)) {
            title = "Departments";
            departmentPanel.refreshTable();
        } else {
            throw new IllegalArgumentException("Unknown dashboard section: " + panelName);
        }
        pageTitle.setText(title);
        cardLayout.show(contentPanel, panelName);
    }

    private void handleLogout() {
        int answer = JOptionPane.showConfirmDialog(this, "Log out of the employee system?",
                "Confirm log out", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            LoginFrame loginFrame = new LoginFrame(new AuthService(), employeeManager, departmentManager);
            loginFrame.setVisible(true);
            dispose();
        }
    }
}
