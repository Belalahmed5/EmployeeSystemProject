package gui;

import filehandling.EmployeeFileHandler;
import gui.Theme.GlassCardPanel;
import gui.Theme.GradientPillButton;
import gui.Theme.MeshBackgroundPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import manager.DepartmentManager;
import manager.EmployeeManager;

public class MainFrame extends JFrame {

    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_EMPLOYEES = "EMPLOYEES";
    public static final String CARD_DEPARTMENTS = "DEPARTMENTS";

    private EmployeeManager employeeManager;
    private DepartmentManager departmentManager;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private DashboardPanel dashboardPanel;
    private EmployeePanel employeePanel;
    private DepartmentPanel departmentPanel;

    private SidebarNavButton dashboardNavBtn;
    private SidebarNavButton employeesNavBtn;
    private SidebarNavButton departmentsNavBtn;

    public MainFrame(EmployeeManager employeeManager, DepartmentManager departmentManager) {
        this.employeeManager = employeeManager;
        this.departmentManager = departmentManager;
        ensureEmployeesCsvInitialized();
        initComponents();
    }

    private void ensureEmployeesCsvInitialized() {
        try {
            File empFile = new File("data/employees.csv");
            if (!empFile.exists()) {
                EmployeeFileHandler.saveEmployees(employeeManager.getAllEmployees());
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Warning: Could not initialize data/employees.csv:\n" + ex.getMessage(),
                    "CSV Initialization Warning",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void initComponents() {
        setTitle("Employee Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 640));
        setSize(1160, 720);
        setLocationRelativeTo(null);

        MeshBackgroundPanel rootBackground = new MeshBackgroundPanel();
        rootBackground.setLayout(new BorderLayout(14, 14));
        rootBackground.setBorder(new EmptyBorder(14, 14, 14, 14));
        setContentPane(rootBackground);

        // Frosted Glass Sidebar
        GlassCardPanel sidebar = new GlassCardPanel(28);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        JLabel brandLabel = new JLabel("EMS Portal");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
        brandLabel.setForeground(Theme.TEXT_PRIMARY);
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLabel = new JLabel("Administrator");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roleLabel.setForeground(Theme.TEXT_MUTED);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brandLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(roleLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 28)));

        dashboardNavBtn = new SidebarNavButton("Dashboard");
        employeesNavBtn = new SidebarNavButton("Employees");
        departmentsNavBtn = new SidebarNavButton("Departments");

        dashboardNavBtn.addActionListener(e -> showCard(CARD_DASHBOARD));
        employeesNavBtn.addActionListener(e -> showCard(CARD_EMPLOYEES));
        departmentsNavBtn.addActionListener(e -> showCard(CARD_DEPARTMENTS));

        sidebar.add(dashboardNavBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(employeesNavBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(departmentsNavBtn);

        sidebar.add(Box.createVerticalGlue());

        GradientPillButton logoutBtn = new GradientPillButton("L O G O U T", true);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> handleLogout());
        sidebar.add(logoutBtn);

        rootBackground.add(sidebar, BorderLayout.WEST);

        // Main Card Content Area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        dashboardPanel = new DashboardPanel(this);
        employeePanel = new EmployeePanel(this);
        departmentPanel = new DepartmentPanel(this);

        contentPanel.add(dashboardPanel, CARD_DASHBOARD);
        contentPanel.add(employeePanel, CARD_EMPLOYEES);
        contentPanel.add(departmentPanel, CARD_DEPARTMENTS);

        rootBackground.add(contentPanel, BorderLayout.CENTER);

        showCard(CARD_DASHBOARD);
    }

    public void showCard(String cardName) {
        if (CARD_DASHBOARD.equals(cardName) && dashboardPanel != null) {
            dashboardPanel.refreshData();
        } else if (CARD_EMPLOYEES.equals(cardName) && employeePanel != null) {
            employeePanel.refreshData();
        } else if (CARD_DEPARTMENTS.equals(cardName) && departmentPanel != null) {
            departmentPanel.refreshData();
        }
        cardLayout.show(contentPanel, cardName);
        updateActiveNavButton(cardName);
    }

    public void openAddEmployee() {
        showCard(CARD_EMPLOYEES);
        if (employeePanel != null) {
            employeePanel.prepareNewEmployeeForm();
        }
    }

    public EmployeeManager getEmployeeManager() {
        return employeeManager;
    }

    public DepartmentManager getDepartmentManager() {
        return departmentManager;
    }

    public void syncManagersQuietly() {
        try {
            this.departmentManager = new DepartmentManager();
            this.employeeManager = new EmployeeManager();
        } catch (IllegalStateException ignored) {
        }
    }

    public void reloadDataFromCsv() {
        try {
            DepartmentManager reloadedDepts = new DepartmentManager();
            EmployeeManager reloadedEmps = new EmployeeManager();
            this.departmentManager = reloadedDepts;
            this.employeeManager = reloadedEmps;
            ensureEmployeesCsvInitialized();
            if (dashboardPanel != null) {
                dashboardPanel.refreshData();
            }
            if (employeePanel != null) {
                employeePanel.refreshData();
            }
            if (departmentPanel != null) {
                departmentPanel.refreshData();
            }
            JOptionPane.showMessageDialog(
                    this,
                    "CSV data reloaded successfully from data/employees.csv and data/departments.csv.",
                    "CSV Synced",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            String details = (ex.getCause() != null && ex.getCause().getMessage() != null)
                    ? "\nReason: " + ex.getCause().getMessage()
                    : "";
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage() + details,
                    "CSV Reload Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateActiveNavButton(String activeCard) {
        dashboardNavBtn.setActive(CARD_DASHBOARD.equals(activeCard));
        employeesNavBtn.setActive(CARD_EMPLOYEES.equals(activeCard));
        departmentsNavBtn.setActive(CARD_DEPARTMENTS.equals(activeCard));
    }

    private static class SidebarNavButton extends JButton {
        private boolean active = false;

        public SidebarNavButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(Theme.TEXT_PRIMARY);
            setHorizontalAlignment(SwingConstants.LEFT);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(178, 42));
            setBorder(new EmptyBorder(10, 16, 10, 14));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (active) {
                g2.setColor(new Color(255, 255, 255, 42));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));

                g2.setColor(Theme.LINE_FOCUS);
                g2.fill(new RoundRectangle2D.Float(0, 6, 4, h - 12, 4, 4));
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}