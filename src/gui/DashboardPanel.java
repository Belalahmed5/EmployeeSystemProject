package gui;

import gui.Theme.GlassCardPanel;
import gui.Theme.GradientPillButton;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import manager.DepartmentManager;
import manager.EmployeeManager;
import model.Department;
import model.Employee;
import model.FullTimeEmployee;
import model.PartTimeEmployee;

public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;

    private JLabel totalEmployeesValue;
    private JLabel employeeSplitSubLabel;
    private JLabel totalDepartmentsValue;
    private JLabel departmentsSubLabel;
    private JLabel totalPayrollValue;
    private JLabel payrollSubLabel;
    private JLabel averageSalaryValue;
    private JLabel averageSalarySubLabel;
    private JLabel csvStatusLabel;

    private DefaultTableModel departmentTableModel;
    private DefaultTableModel employeeTableModel;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        // 1. Top Welcome Banner Card
        GlassCardPanel headerCard = new GlassCardPanel(24);
        headerCard.setLayout(new BorderLayout(12, 0));
        headerCard.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel welcomeTextPanel = new JPanel();
        welcomeTextPanel.setOpaque(false);
        welcomeTextPanel.setLayout(new BoxLayout(welcomeTextPanel, BoxLayout.Y_AXIS));

        JLabel welcomeTitle = new JLabel("Welcome, Administrator!");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        welcomeTitle.setForeground(Theme.TEXT_PRIMARY);
        welcomeTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        csvStatusLabel = new JLabel("CSV Storage Synced  •  data/employees.csv & data/departments.csv");
        csvStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        csvStatusLabel.setForeground(Theme.TEXT_MUTED);
        csvStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        welcomeTextPanel.add(welcomeTitle);
        welcomeTextPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        welcomeTextPanel.add(csvStatusLabel);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        headerActions.setOpaque(false);

        GradientPillButton syncCsvBtn = new GradientPillButton("Reload CSV", false);
        syncCsvBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        syncCsvBtn.addActionListener(e -> mainFrame.reloadDataFromCsv());

        GradientPillButton quickAddBtn = new GradientPillButton("+ Add Employee", true);
        quickAddBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        quickAddBtn.addActionListener(e -> mainFrame.openAddEmployee());

        headerActions.add(syncCsvBtn);
        headerActions.add(quickAddBtn);

        headerCard.add(welcomeTextPanel, BorderLayout.CENTER);
        headerCard.add(headerActions, BorderLayout.EAST);

        // 2. Center Body: KPI Cards + Quick Navigation Bar + Split Overview Tables
        JPanel bodyPanel = new JPanel(new BorderLayout(0, 12));
        bodyPanel.setOpaque(false);

        JPanel topStatsAndNav = new JPanel();
        topStatsAndNav.setOpaque(false);
        topStatsAndNav.setLayout(new BoxLayout(topStatsAndNav, BoxLayout.Y_AXIS));

        // 4 KPI Metric Cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

        totalEmployeesValue = new JLabel("0");
        employeeSplitSubLabel = new JLabel("0 Full-Time  •  0 Part-Time");
        kpiGrid.add(createStatCard("TOTAL EMPLOYEES", totalEmployeesValue, employeeSplitSubLabel));

        totalDepartmentsValue = new JLabel("0");
        departmentsSubLabel = new JLabel("Active company units");
        kpiGrid.add(createStatCard("DEPARTMENTS", totalDepartmentsValue, departmentsSubLabel));

        totalPayrollValue = new JLabel("0.00 EGP");
        payrollSubLabel = new JLabel("Polymorphic monthly total");
        kpiGrid.add(createStatCard("MONTHLY PAYROLL", totalPayrollValue, payrollSubLabel));

        averageSalaryValue = new JLabel("0.00 EGP");
        averageSalarySubLabel = new JLabel("Average per employee");
        kpiGrid.add(createStatCard("AVERAGE SALARY", averageSalaryValue, averageSalarySubLabel));

        // Compact Quick Actions Bar
        GlassCardPanel navCard = new GlassCardPanel(20);
        navCard.setLayout(new BorderLayout(10, 0));
        navCard.setBorder(new EmptyBorder(10, 18, 10, 18));
        navCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel quickTitle = new JLabel("Quick Actions:");
        quickTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        quickTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel quickButtonsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickButtonsRow.setOpaque(false);

        GradientPillButton viewEmployeesBtn = new GradientPillButton("View & Search", false);
        viewEmployeesBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        viewEmployeesBtn.addActionListener(e -> mainFrame.showCard(MainFrame.CARD_EMPLOYEES));

        GradientPillButton updateDeleteBtn = new GradientPillButton("Update / Delete", false);
        updateDeleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        updateDeleteBtn.addActionListener(e -> mainFrame.showCard(MainFrame.CARD_EMPLOYEES));

        GradientPillButton manageDeptsBtn = new GradientPillButton("Departments", false);
        manageDeptsBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        manageDeptsBtn.addActionListener(e -> mainFrame.showCard(MainFrame.CARD_DEPARTMENTS));

        quickButtonsRow.add(viewEmployeesBtn);
        quickButtonsRow.add(updateDeleteBtn);
        quickButtonsRow.add(manageDeptsBtn);

        navCard.add(quickTitle, BorderLayout.WEST);
        navCard.add(quickButtonsRow, BorderLayout.CENTER);

        topStatsAndNav.add(kpiGrid);
        topStatsAndNav.add(Box.createRigidArea(new Dimension(0, 12)));
        topStatsAndNav.add(navCard);

        // Split Overview Tables
        JPanel tablesGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        tablesGrid.setOpaque(false);

        tablesGrid.add(createDepartmentSummaryCard());
        tablesGrid.add(createEmployeeSummaryCard());

        bodyPanel.add(topStatsAndNav, BorderLayout.NORTH);
        bodyPanel.add(tablesGrid, BorderLayout.CENTER);

        add(headerCard, BorderLayout.NORTH);
        add(bodyPanel, BorderLayout.CENTER);
    }

    private GlassCardPanel createStatCard(String title, JLabel valueLabel, JLabel subLabel) {
        GlassCardPanel card = new GlassCardPanel(22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLbl.setForeground(Theme.TEXT_MUTED);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(Theme.TEXT_PRIMARY);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLabel.setForeground(new Color(195, 210, 245, 210));
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLbl);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(subLabel);

        return card;
    }

    private GlassCardPanel createDepartmentSummaryCard() {
        GlassCardPanel card = new GlassCardPanel(24);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel title = new JLabel("Departments Breakdown");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Theme.TEXT_PRIMARY);

        GradientPillButton openBtn = new GradientPillButton("Open →", false);
        openBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        openBtn.addActionListener(e -> mainFrame.showCard(MainFrame.CARD_DEPARTMENTS));

        topRow.add(title, BorderLayout.WEST);
        topRow.add(openBtn, BorderLayout.EAST);

        String[] cols = {"ID", "Department", "Staff", "Payroll (EGP)"};
        departmentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(departmentTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane scrollPane = new JScrollPane(table);
        Theme.styleGlassTable(table, scrollPane);

        TableColumnModel cm = table.getColumnModel();
        cm.getColumn(0).setPreferredWidth(45);
        cm.getColumn(0).setMaxWidth(60);
        cm.getColumn(1).setPreferredWidth(155);
        cm.getColumn(2).setPreferredWidth(55);
        cm.getColumn(2).setMaxWidth(70);
        cm.getColumn(3).setPreferredWidth(105);

        card.add(topRow, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private GlassCardPanel createEmployeeSummaryCard() {
        GlassCardPanel card = new GlassCardPanel(24);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel title = new JLabel("Registered Employees & Salaries");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Theme.TEXT_PRIMARY);

        GradientPillButton viewAllBtn = new GradientPillButton("Manage →", false);
        viewAllBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        viewAllBtn.addActionListener(e -> mainFrame.showCard(MainFrame.CARD_EMPLOYEES));

        topRow.add(title, BorderLayout.WEST);
        topRow.add(viewAllBtn, BorderLayout.EAST);

        String[] cols = {"ID", "Name", "Dept", "Type", "Salary (EGP)"};
        employeeTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(employeeTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane scrollPane = new JScrollPane(table);
        Theme.styleGlassTable(table, scrollPane);

        TableColumnModel cm = table.getColumnModel();
        cm.getColumn(0).setPreferredWidth(42);
        cm.getColumn(0).setMaxWidth(58);
        cm.getColumn(1).setPreferredWidth(120);
        cm.getColumn(2).setPreferredWidth(95);
        cm.getColumn(3).setPreferredWidth(78);
        cm.getColumn(4).setPreferredWidth(95);

        card.add(topRow, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    public final void refreshData() {
        EmployeeManager empManager = mainFrame.getEmployeeManager();
        DepartmentManager deptManager = mainFrame.getDepartmentManager();

        ArrayList<Employee> employees = empManager.getAllEmployees();
        ArrayList<Department> departments = deptManager.getAllDepartments();

        int fullTimeCount = 0;
        int partTimeCount = 0;
        double totalPayroll = 0.0;

        employeeTableModel.setRowCount(0);
        for (Employee emp : employees) {
            if (emp instanceof FullTimeEmployee) {
                fullTimeCount++;
            } else if (emp instanceof PartTimeEmployee) {
                partTimeCount++;
            }
            double salary = emp.calculateSalary();
            totalPayroll += salary;

            employeeTableModel.addRow(new Object[]{
                emp.getId(),
                emp.getFullName(),
                emp.getDepartment(),
                emp.getEmployeeType(),
                String.format("%,.2f", salary)
            });
        }

        int totalEmpCount = employees.size();
        double avgSalary = (totalEmpCount > 0) ? (totalPayroll / totalEmpCount) : 0.0;

        totalEmployeesValue.setText(String.valueOf(totalEmpCount));
        employeeSplitSubLabel.setText(fullTimeCount + " Full-Time  •  " + partTimeCount + " Part-Time");

        totalDepartmentsValue.setText(String.valueOf(departments.size()));
        departmentsSubLabel.setText(departments.isEmpty() ? "No departments configured" : "Active company units");

        totalPayrollValue.setText(String.format("%,.2f EGP", totalPayroll));
        averageSalaryValue.setText(String.format("%,.2f EGP", avgSalary));

        departmentTableModel.setRowCount(0);
        for (Department dept : departments) {
            ArrayList<Employee> deptStaff = empManager.searchByDepartment(dept.getDepartmentName());
            double deptPayroll = 0.0;
            for (Employee e : deptStaff) {
                deptPayroll += e.calculateSalary();
            }
            departmentTableModel.addRow(new Object[]{
                dept.getDepartmentID(),
                dept.getDepartmentName(),
                deptStaff.size(),
                String.format("%,.2f", deptPayroll)
            });
        }

        csvStatusLabel.setText("CSV Storage Active  •  " + totalEmpCount + " employee(s), "
                + departments.size() + " department(s) synced");
    }
}