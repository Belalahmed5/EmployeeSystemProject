package gui;

import gui.Theme.GlassCardPanel;
import gui.Theme.GlassTextField;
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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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

public class DepartmentPanel extends JPanel {

    private final MainFrame mainFrame;

    // Form Fields
    private JLabel formModeLabel;
    private GlassTextField deptIdField;
    private GlassTextField deptNameField;

    // Search Controls
    private JComboBox<String> searchCriteriaCombo;
    private GlassTextField searchInputField;

    // Departments Table
    private DefaultTableModel departmentTableModel;
    private JTable departmentTable;
    private JLabel deptCountLabel;

    // Selected Department Staff Preview Table
    private JLabel selectedDeptStaffTitle;
    private DefaultTableModel staffPreviewTableModel;

    // Selection State
    private Integer selectedOldDeptId = null;
    private String selectedOldDeptName = null;

    public DepartmentPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setOpaque(false);
        setLayout(new BorderLayout(12, 0));

        add(createFormCard(), BorderLayout.WEST);
        add(createRightContentPanel(), BorderLayout.CENTER);
    }

    private GlassCardPanel createFormCard() {
        GlassCardPanel formCard = new GlassCardPanel(24);
        formCard.setPreferredSize(new Dimension(295, 0));
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Department Form");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formModeLabel = new JLabel("Mode: Add New Department");
        formModeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        formModeLabel.setForeground(new Color(180, 205, 255));
        formModeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        headerPanel.add(formModeLabel);

        // Input Fields
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setOpaque(false);
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));

        deptIdField = new GlassTextField("e.g. 6", GlassTextField.IconType.NONE);
        deptNameField = new GlassTextField("e.g. Engineering", GlassTextField.IconType.NONE);

        fieldsPanel.add(createLabeledField("Department ID *", deptIdField));
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        fieldsPanel.add(createLabeledField("Department Name *", deptNameField));
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 18)));

        JLabel hintLabel = new JLabel("<html><body style='width:225px;'>"
                + "• Department IDs and Names must be unique (case-insensitive).<br>"
                + "• Departments with assigned employees cannot be deleted."
                + "</body></html>");
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintLabel.setForeground(Theme.TEXT_MUTED);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(hintLabel);

        // Action Buttons
        JPanel buttonsArea = new JPanel();
        buttonsArea.setOpaque(false);
        buttonsArea.setLayout(new BoxLayout(buttonsArea, BoxLayout.Y_AXIS));

        JPanel primaryRow = new JPanel(new GridLayout(1, 2, 8, 0));
        primaryRow.setOpaque(false);
        primaryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        GradientPillButton addBtn = new GradientPillButton("Add", true);
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addBtn.addActionListener(e -> handleAddDepartment());

        GradientPillButton updateBtn = new GradientPillButton("Update", false);
        updateBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        updateBtn.addActionListener(e -> handleUpdateDepartment());

        primaryRow.add(addBtn);
        primaryRow.add(updateBtn);

        GradientPillButton clearBtn = new GradientPillButton("Clear / New Form", false);
        clearBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        clearBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        clearBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        clearBtn.addActionListener(e -> clearForm());

        buttonsArea.add(primaryRow);
        buttonsArea.add(Box.createRigidArea(new Dimension(0, 7)));
        buttonsArea.add(clearBtn);

        formCard.add(headerPanel, BorderLayout.NORTH);
        formCard.add(fieldsPanel, BorderLayout.CENTER);
        formCard.add(buttonsArea, BorderLayout.SOUTH);

        return formCard;
    }

    private JPanel createRightContentPanel() {
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 0, 12));
        rightPanel.setOpaque(false);

        rightPanel.add(createDepartmentsDirectoryCard());
        rightPanel.add(createAssignedStaffCard());

        return rightPanel;
    }

    private GlassCardPanel createDepartmentsDirectoryCard() {
        GlassCardPanel card = new GlassCardPanel(24);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        // Top Search Header
        JPanel topControls = new JPanel(new BorderLayout(8, 0));
        topControls.setOpaque(false);

        JLabel titleLabel = new JLabel("Departments Directory");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Theme.TEXT_PRIMARY);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchRow.setOpaque(false);

        searchCriteriaCombo = new JComboBox<>(new String[]{"By ID", "By Name"});
        Theme.styleGlassComboBox(searchCriteriaCombo);
        searchCriteriaCombo.setPreferredSize(new Dimension(92, 30));

        searchInputField = new GlassTextField("Search...", GlassTextField.IconType.NONE);
        searchInputField.setPreferredSize(new Dimension(130, 30));
        searchInputField.addActionListener(e -> handleSearch());

        GradientPillButton searchBtn = new GradientPillButton("Search", true);
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        searchBtn.addActionListener(e -> handleSearch());

        GradientPillButton showAllBtn = new GradientPillButton("Show All", false);
        showAllBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        showAllBtn.addActionListener(e -> resetSearch());

        searchRow.add(searchCriteriaCombo);
        searchRow.add(searchInputField);
        searchRow.add(searchBtn);
        searchRow.add(showAllBtn);

        topControls.add(titleLabel, BorderLayout.WEST);
        topControls.add(searchRow, BorderLayout.EAST);

        // Departments JTable
        String[] cols = {"Department ID", "Department Name", "Assigned Staff", "Monthly Payroll (EGP)"};
        departmentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        departmentTable = new JTable(departmentTableModel);
        departmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        departmentTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JScrollPane scrollPane = new JScrollPane(departmentTable);
        Theme.styleGlassTable(departmentTable, scrollPane);

        TableColumnModel cm = departmentTable.getColumnModel();
        cm.getColumn(0).setPreferredWidth(95);
        cm.getColumn(1).setPreferredWidth(185);
        cm.getColumn(2).setPreferredWidth(105);
        cm.getColumn(3).setPreferredWidth(150);

        departmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedDepartmentIntoForm();
            }
        });

        // Bottom Bar
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        deptCountLabel = new JLabel("Showing 0 department(s)");
        deptCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        deptCountLabel.setForeground(Theme.TEXT_MUTED);

        GradientPillButton deleteBtn = new GradientPillButton("Delete Selected", true);
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        deleteBtn.addActionListener(e -> handleDeleteDepartment());

        bottomBar.add(deptCountLabel, BorderLayout.WEST);
        bottomBar.add(deleteBtn, BorderLayout.EAST);

        card.add(topControls, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);

        return card;
    }

    private GlassCardPanel createAssignedStaffCard() {
        GlassCardPanel card = new GlassCardPanel(24);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        selectedDeptStaffTitle = new JLabel("Assigned Employees (Select a department above)");
        selectedDeptStaffTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        selectedDeptStaffTitle.setForeground(Theme.TEXT_PRIMARY);

        String[] cols = {"Emp ID", "Full Name", "Position", "Type", "Salary (EGP)"};
        staffPreviewTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable staffTable = new JTable(staffPreviewTableModel);
        staffTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        staffTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JScrollPane scrollPane = new JScrollPane(staffTable);
        Theme.styleGlassTable(staffTable, scrollPane);

        TableColumnModel cm = staffTable.getColumnModel();
        cm.getColumn(0).setPreferredWidth(60);
        cm.getColumn(1).setPreferredWidth(155);
        cm.getColumn(2).setPreferredWidth(135);
        cm.getColumn(3).setPreferredWidth(85);
        cm.getColumn(4).setPreferredWidth(105);

        card.add(selectedDeptStaffTitle, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private JPanel createLabeledField(String labelText, GlassTextField field) {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(Theme.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setPreferredSize(new Dimension(250, 34));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        wrapper.add(label);
        wrapper.add(Box.createRigidArea(new Dimension(0, 3)));
        wrapper.add(field);
        return wrapper;
    }

    public final void refreshData() {
        populateDepartmentsTable(mainFrame.getDepartmentManager().getAllDepartments());
        if (selectedOldDeptName != null) {
            populateStaffPreview(selectedOldDeptName);
        } else {
            staffPreviewTableModel.setRowCount(0);
            selectedDeptStaffTitle.setText("Assigned Employees (Select a department above)");
        }
    }

    private void populateDepartmentsTable(ArrayList<Department> list) {
        EmployeeManager empManager = mainFrame.getEmployeeManager();
        departmentTableModel.setRowCount(0);

        for (Department dept : list) {
            ArrayList<Employee> staff = empManager.searchByDepartment(dept.getDepartmentName());
            double payroll = 0.0;
            for (Employee e : staff) {
                payroll += e.calculateSalary();
            }
            departmentTableModel.addRow(new Object[]{
                dept.getDepartmentID(),
                dept.getDepartmentName(),
                staff.size(),
                String.format("%,.2f", payroll)
            });
        }

        int totalDepts = mainFrame.getDepartmentManager().getDepartmentCount();
        deptCountLabel.setText("Showing " + list.size() + " of " + totalDepts + " department(s)");
    }

    private void populateStaffPreview(String departmentName) {
        ArrayList<Employee> staff = mainFrame.getEmployeeManager().searchByDepartment(departmentName);
        staffPreviewTableModel.setRowCount(0);
        for (Employee emp : staff) {
            staffPreviewTableModel.addRow(new Object[]{
                emp.getId(),
                emp.getFullName(),
                emp.getPosition(),
                emp.getEmployeeType(),
                String.format("%,.2f", emp.calculateSalary())
            });
        }
        selectedDeptStaffTitle.setText("Assigned Employees in " + departmentName + " (" + staff.size() + ")");
    }

    private void loadSelectedDepartmentIntoForm() {
        int row = departmentTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        int deptId = (int) departmentTableModel.getValueAt(row, 0);
        Department dept = mainFrame.getDepartmentManager().searchDepartmentByID(deptId);
        if (dept == null) {
            return;
        }

        selectedOldDeptId = dept.getDepartmentID();
        selectedOldDeptName = dept.getDepartmentName();
        formModeLabel.setText("Mode: Editing Department ID #" + selectedOldDeptId);

        deptIdField.setText(String.valueOf(dept.getDepartmentID()));
        deptNameField.setText(dept.getDepartmentName());
        populateStaffPreview(dept.getDepartmentName());
    }

    private void clearForm() {
        selectedOldDeptId = null;
        selectedOldDeptName = null;
        formModeLabel.setText("Mode: Add New Department");
        deptIdField.setText("");
        deptNameField.setText("");
        departmentTable.clearSelection();
        staffPreviewTableModel.setRowCount(0);
        selectedDeptStaffTitle.setText("Assigned Employees (Select a department above)");
    }

    private void handleAddDepartment() {
        String idText = deptIdField.getText().trim();
        String nameText = deptNameField.getText().trim();

        if (idText.isEmpty() || nameText.isEmpty()) {
            showValidationError("Please enter both Department ID and Department Name.");
            return;
        }

        int deptId;
        try {
            deptId = Integer.parseInt(idText);
            if (deptId <= 0) {
                showValidationError("Department ID must be a positive integer.");
                return;
            }
        } catch (NumberFormatException ex) {
            showValidationError("Department ID must be a valid integer.");
            return;
        }

        DepartmentManager deptManager = mainFrame.getDepartmentManager();
        if (deptManager.searchDepartmentByID(deptId) != null) {
            showValidationError("Department ID " + deptId + " already exists.");
            return;
        }
        if (deptManager.searchDepartmentByName(nameText) != null) {
            showValidationError("A department named \"" + nameText + "\" already exists (case-insensitive).");
            return;
        }

        try {
            boolean added = deptManager.addDepartment(new Department(deptId, nameText));
            if (!added) {
                showValidationError("Could not add department (duplicate ID or Name rejected).");
                return;
            }
            resetSearch();
            clearForm();
            JOptionPane.showMessageDialog(
                    this,
                    "Department added successfully and saved to CSV!",
                    "Department Added",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            handleCsvSaveFailure(ex);
        }
    }

    private void handleUpdateDepartment() {
        if (selectedOldDeptId == null || selectedOldDeptName == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a department from the table before updating.",
                    "No Department Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String idText = deptIdField.getText().trim();
        String newName = deptNameField.getText().trim();

        if (idText.isEmpty() || newName.isEmpty()) {
            showValidationError("Please enter both Department ID and Department Name.");
            return;
        }

        int newId;
        try {
            newId = Integer.parseInt(idText);
            if (newId <= 0) {
                showValidationError("Department ID must be a positive integer.");
                return;
            }
        } catch (NumberFormatException ex) {
            showValidationError("Department ID must be a valid integer.");
            return;
        }

        DepartmentManager deptManager = mainFrame.getDepartmentManager();
        if (newId != selectedOldDeptId && deptManager.searchDepartmentByID(newId) != null) {
            showValidationError("Department ID " + newId + " is already used by another department.");
            return;
        }
        if (!newName.equalsIgnoreCase(selectedOldDeptName) && deptManager.searchDepartmentByName(newName) != null) {
            showValidationError("Department name \"" + newName + "\" is already used by another department.");
            return;
        }

        if (newId == selectedOldDeptId && newName.equals(selectedOldDeptName)) {
            JOptionPane.showMessageDialog(
                    this,
                    "No changes were made to the selected department.",
                    "No Changes",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try {
            int oldId = selectedOldDeptId;
            String oldName = selectedOldDeptName;

            deptManager.deleteDepartment(oldId);
            boolean reAdded = deptManager.addDepartment(new Department(newId, newName));
            if (!reAdded) {
                // Rollback if unexpected conflict occurred
                deptManager.addDepartment(new Department(oldId, oldName));
                showValidationError("Could not update department due to duplicate ID or Name.");
                return;
            }

            // If department name changed, update assigned employees in employees.csv too
            if (!newName.equals(oldName)) {
                EmployeeManager empManager = mainFrame.getEmployeeManager();
                ArrayList<Employee> affectedEmployees = empManager.searchByDepartment(oldName);
                for (Employee emp : affectedEmployees) {
                    emp.setDepartment(newName);
                    empManager.updateEmployee(emp.getId(), emp);
                }
            }

            resetSearch();
            clearForm();
            JOptionPane.showMessageDialog(
                    this,
                    "Department updated successfully and CSV files synchronized!",
                    "Department Updated",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            handleCsvSaveFailure(ex);
        }
    }

    private void handleDeleteDepartment() {
        int row = departmentTable.getSelectedRow();
        Integer targetId = null;
        if (row >= 0) {
            targetId = (int) departmentTableModel.getValueAt(row, 0);
        } else if (selectedOldDeptId != null) {
            targetId = selectedOldDeptId;
        }

        if (targetId == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a department from the table before deleting.",
                    "No Department Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Department target = mainFrame.getDepartmentManager().searchDepartmentByID(targetId);
        if (target == null) {
            return;
        }

        // Prevent deleting a department that still has assigned employees
        ArrayList<Employee> assignedStaff = mainFrame.getEmployeeManager().searchByDepartment(target.getDepartmentName());
        if (!assignedStaff.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cannot delete department \"" + target.getDepartmentName() + "\" because "
                    + assignedStaff.size() + " employee(s) are currently assigned to it.\n"
                    + "Reassign or delete those employees first.",
                    "Department In Use",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete department \"" + target.getDepartmentName() + "\" (ID: " + targetId + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean deleted = mainFrame.getDepartmentManager().deleteDepartment(targetId);
            if (deleted) {
                resetSearch();
                clearForm();
                JOptionPane.showMessageDialog(
                        this,
                        "Department deleted successfully and CSV updated.",
                        "Deleted",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (IllegalStateException ex) {
            handleCsvSaveFailure(ex);
        }
    }

    private void handleSearch() {
        String query = searchInputField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a Department ID or Name to search.",
                    "Empty Search Query",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        DepartmentManager deptManager = mainFrame.getDepartmentManager();
        ArrayList<Department> matches = new ArrayList<>();
        String mode = String.valueOf(searchCriteriaCombo.getSelectedItem());

        if ("By ID".equals(mode)) {
            int searchId;
            try {
                searchId = Integer.parseInt(query);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid integer Department ID.",
                        "Invalid Search ID",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            Department found = deptManager.searchDepartmentByID(searchId);
            if (found != null) {
                matches.add(found);
            }
        } else {
            String lowerQuery = query.toLowerCase();
            for (Department dept : deptManager.getAllDepartments()) {
                if (dept.getDepartmentName().toLowerCase().contains(lowerQuery)) {
                    matches.add(dept);
                }
            }
        }

        populateDepartmentsTable(matches);
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No matching department found for \"" + query + "\".",
                    "Not Found",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void resetSearch() {
        searchInputField.setText("");
        populateDepartmentsTable(mainFrame.getDepartmentManager().getAllDepartments());
    }

    private void handleCsvSaveFailure(IllegalStateException ex) {
        String details = (ex.getCause() != null && ex.getCause().getMessage() != null)
                ? "\nReason: " + ex.getCause().getMessage()
                : "";
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage() + details + "\nRe-syncing view with saved CSV file.",
                "CSV File Save Error",
                JOptionPane.ERROR_MESSAGE
        );
        mainFrame.syncManagersQuietly();
        refreshData();
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Validation Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
