package gui;

import gui.Theme.GlassCardPanel;
import gui.Theme.GlassTextField;
import gui.Theme.GradientPillButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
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
import model.FullTimeEmployee;
import model.PartTimeEmployee;

public class EmployeePanel extends JPanel {

    private static final String TYPE_FULL_TIME = "Full-Time";
    private static final String TYPE_PART_TIME = "Part-Time";
    private static final String ALL_DEPARTMENTS = "All Departments";

    private final MainFrame mainFrame;

    // Form Fields
    private JLabel formModeLabel;
    private GlassTextField idField;
    private GlassTextField nameField;
    private GlassTextField ageField;
    private JComboBox<String> departmentCombo;
    private GlassTextField positionField;
    private JComboBox<String> typeCombo;

    // Dynamic Salary Card Panel
    private CardLayout salaryCardLayout;
    private JPanel salaryCardsContainer;
    private GlassTextField basicSalaryField;
    private GlassTextField bonusField;
    private GlassTextField hourlyRateField;
    private GlassTextField hoursWorkedField;

    // Search & Filter Controls
    private JComboBox<String> searchCriteriaCombo;
    private GlassTextField searchInputField;
    private JComboBox<String> departmentFilterCombo;

    // Table & Selection State
    private DefaultTableModel employeeTableModel;
    private JTable employeeTable;
    private JLabel tableCountLabel;
    private Integer selectedOldId = null;

    public EmployeePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setOpaque(false);
        setLayout(new BorderLayout(12, 0));

        add(createFormCard(), BorderLayout.WEST);
        add(createDirectoryCard(), BorderLayout.CENTER);
    }

    private GlassCardPanel createFormCard() {
        GlassCardPanel formCard = new GlassCardPanel(24);
        formCard.setPreferredSize(new Dimension(295, 0));
        formCard.setLayout(new BorderLayout(0, 10));
        formCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Form Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Employee Form");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formModeLabel = new JLabel("Mode: Add New Employee");
        formModeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        formModeLabel.setForeground(new Color(180, 205, 255));
        formModeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        headerPanel.add(formModeLabel);

        // Form Fields Container
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setOpaque(false);
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));

        idField = new GlassTextField("e.g. 101", GlassTextField.IconType.NONE);
        nameField = new GlassTextField("Full Name", GlassTextField.IconType.NONE);
        ageField = new GlassTextField("e.g. 28", GlassTextField.IconType.NONE);
        positionField = new GlassTextField("e.g. Software Engineer", GlassTextField.IconType.NONE);

        departmentCombo = new JComboBox<>();
        Theme.styleGlassComboBox(departmentCombo);
        departmentCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        departmentCombo.setPreferredSize(new Dimension(250, 32));
        departmentCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        typeCombo = new JComboBox<>(new String[]{TYPE_FULL_TIME, TYPE_PART_TIME});
        Theme.styleGlassComboBox(typeCombo);
        typeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        typeCombo.setPreferredSize(new Dimension(250, 32));
        typeCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        typeCombo.addActionListener(e -> switchSalaryCard());

        fieldsPanel.add(createLabeledField("Employee ID *", idField));
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 7)));
        fieldsPanel.add(createLabeledField("Full Name *", nameField));
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 7)));
        fieldsPanel.add(createLabeledField("Age *", ageField));
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 7)));
        fieldsPanel.add(createLabeledCombo("Department *", departmentCombo));
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 7)));
        fieldsPanel.add(createLabeledField("Position *", positionField));
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 7)));
        fieldsPanel.add(createLabeledCombo("Employment Type *", typeCombo));
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // Dynamic Salary Fields
        salaryCardLayout = new CardLayout();
        salaryCardsContainer = new JPanel(salaryCardLayout);
        salaryCardsContainer.setOpaque(false);
        salaryCardsContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        salaryCardsContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        JPanel fullTimePanel = new JPanel();
        fullTimePanel.setOpaque(false);
        fullTimePanel.setLayout(new BoxLayout(fullTimePanel, BoxLayout.Y_AXIS));
        basicSalaryField = new GlassTextField("e.g. 15000", GlassTextField.IconType.NONE);
        bonusField = new GlassTextField("e.g. 2000", GlassTextField.IconType.NONE);
        fullTimePanel.add(createLabeledField("Basic Monthly Salary (EGP) *", basicSalaryField));
        fullTimePanel.add(Box.createRigidArea(new Dimension(0, 7)));
        fullTimePanel.add(createLabeledField("Monthly Bonus (EGP) *", bonusField));

        JPanel partTimePanel = new JPanel();
        partTimePanel.setOpaque(false);
        partTimePanel.setLayout(new BoxLayout(partTimePanel, BoxLayout.Y_AXIS));
        hourlyRateField = new GlassTextField("e.g. 100", GlassTextField.IconType.NONE);
        hoursWorkedField = new GlassTextField("e.g. 80", GlassTextField.IconType.NONE);
        partTimePanel.add(createLabeledField("Hourly Rate (EGP) *", hourlyRateField));
        partTimePanel.add(Box.createRigidArea(new Dimension(0, 7)));
        partTimePanel.add(createLabeledField("Hours Worked / Month *", hoursWorkedField));

        salaryCardsContainer.add(fullTimePanel, TYPE_FULL_TIME);
        salaryCardsContainer.add(partTimePanel, TYPE_PART_TIME);
        fieldsPanel.add(salaryCardsContainer);

        // Form Action Buttons
        JPanel buttonsArea = new JPanel();
        buttonsArea.setOpaque(false);
        buttonsArea.setLayout(new BoxLayout(buttonsArea, BoxLayout.Y_AXIS));

        JPanel primaryRow = new JPanel(new GridLayout(1, 2, 8, 0));
        primaryRow.setOpaque(false);
        primaryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        GradientPillButton addBtn = new GradientPillButton("Add", true);
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addBtn.addActionListener(e -> handleAddEmployee());

        GradientPillButton updateBtn = new GradientPillButton("Update", false);
        updateBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        updateBtn.addActionListener(e -> handleUpdateEmployee());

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

    private GlassCardPanel createDirectoryCard() {
        GlassCardPanel directoryCard = new GlassCardPanel(24);
        directoryCard.setLayout(new BorderLayout(0, 10));
        directoryCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Top Search & Department Filter Bar
        JPanel topControls = new JPanel();
        topControls.setOpaque(false);
        topControls.setLayout(new BoxLayout(topControls, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Employee Directory & Search");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        searchCriteriaCombo = new JComboBox<>(new String[]{"By ID", "By Name"});
        Theme.styleGlassComboBox(searchCriteriaCombo);
        searchCriteriaCombo.setPreferredSize(new Dimension(95, 32));

        searchInputField = new GlassTextField("Search...", GlassTextField.IconType.NONE);
        searchInputField.setPreferredSize(new Dimension(135, 32));
        searchInputField.addActionListener(e -> handleSearch());

        GradientPillButton searchBtn = new GradientPillButton("Search", true);
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchBtn.addActionListener(e -> handleSearch());

        departmentFilterCombo = new JComboBox<>();
        Theme.styleGlassComboBox(departmentFilterCombo);
        departmentFilterCombo.setPreferredSize(new Dimension(145, 32));
        departmentFilterCombo.addActionListener(e -> {
            if (departmentFilterCombo.getSelectedItem() != null) {
                handleDepartmentFilter(true);
            }
        });

        GradientPillButton resetBtn = new GradientPillButton("Show All", false);
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        resetBtn.addActionListener(e -> resetSearchAndFilter());

        searchRow.add(searchCriteriaCombo);
        searchRow.add(searchInputField);
        searchRow.add(searchBtn);
        searchRow.add(departmentFilterCombo);
        searchRow.add(resetBtn);

        topControls.add(titleLabel);
        topControls.add(Box.createRigidArea(new Dimension(0, 4)));
        topControls.add(searchRow);

        // Center JTable
        String[] columns = {
            "ID", "Full Name", "Age", "Department", "Position", "Type", "Pay Breakdown", "Salary (EGP)"
        };
        employeeTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employeeTable = new JTable(employeeTableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        Theme.styleGlassTable(employeeTable, scrollPane);
        configureTableColumnWidths();

        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
            }
        });

        // Bottom Footer Bar
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        tableCountLabel = new JLabel("Showing 0 employee(s)");
        tableCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableCountLabel.setForeground(Theme.TEXT_MUTED);

        GradientPillButton deleteBtn = new GradientPillButton("Delete Selected", true);
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        deleteBtn.addActionListener(e -> handleDeleteEmployee());

        bottomBar.add(tableCountLabel, BorderLayout.WEST);
        bottomBar.add(deleteBtn, BorderLayout.EAST);

        directoryCard.add(topControls, BorderLayout.NORTH);
        directoryCard.add(scrollPane, BorderLayout.CENTER);
        directoryCard.add(bottomBar, BorderLayout.SOUTH);

        return directoryCard;
    }

    private void configureTableColumnWidths() {
        TableColumnModel cm = employeeTable.getColumnModel();
        cm.getColumn(0).setPreferredWidth(50);   // ID
        cm.getColumn(1).setPreferredWidth(145);  // Full Name
        cm.getColumn(2).setPreferredWidth(45);   // Age
        cm.getColumn(3).setPreferredWidth(115);  // Department
        cm.getColumn(4).setPreferredWidth(120);  // Position
        cm.getColumn(5).setPreferredWidth(82);   // Type
        cm.getColumn(6).setPreferredWidth(165);  // Pay Breakdown
        cm.getColumn(7).setPreferredWidth(105);  // Salary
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

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        field.setPreferredSize(new Dimension(250, 32));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        wrapper.add(label);
        wrapper.add(Box.createRigidArea(new Dimension(0, 2)));
        wrapper.add(field);
        return wrapper;
    }

    private JPanel createLabeledCombo(String labelText, JComboBox<String> combo) {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(Theme.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        wrapper.add(label);
        wrapper.add(Box.createRigidArea(new Dimension(0, 3)));
        wrapper.add(combo);
        return wrapper;
    }

    private void switchSalaryCard() {
        String selectedType = (String) typeCombo.getSelectedItem();
        if (TYPE_PART_TIME.equals(selectedType)) {
            salaryCardLayout.show(salaryCardsContainer, TYPE_PART_TIME);
        } else {
            salaryCardLayout.show(salaryCardsContainer, TYPE_FULL_TIME);
        }
    }

    public final void refreshData() {
        reloadDepartmentDropdowns();
        handleDepartmentFilter(false);
    }

    public void prepareNewEmployeeForm() {
        clearForm();
        idField.requestFocusInWindow();
    }

    private void reloadDepartmentDropdowns() {
        DepartmentManager deptManager = mainFrame.getDepartmentManager();
        ArrayList<Department> departments = deptManager.getAllDepartments();

        Object prevFormDept = departmentCombo.getSelectedItem();
        departmentCombo.removeAllItems();
        for (Department d : departments) {
            departmentCombo.addItem(d.getDepartmentName());
        }
        if (prevFormDept != null) {
            departmentCombo.setSelectedItem(prevFormDept);
        }

        var listeners = departmentFilterCombo.getActionListeners();
        for (var l : listeners) {
            departmentFilterCombo.removeActionListener(l);
        }
        Object prevFilter = departmentFilterCombo.getSelectedItem();
        departmentFilterCombo.removeAllItems();
        departmentFilterCombo.addItem(ALL_DEPARTMENTS);
        for (Department d : departments) {
            departmentFilterCombo.addItem(d.getDepartmentName());
        }
        if (prevFilter != null) {
            departmentFilterCombo.setSelectedItem(prevFilter);
        }
        if (departmentFilterCombo.getSelectedIndex() < 0) {
            departmentFilterCombo.setSelectedIndex(0);
        }
        for (var l : listeners) {
            departmentFilterCombo.addActionListener(l);
        }
    }

    private void populateTable(ArrayList<Employee> list) {
        employeeTableModel.setRowCount(0);
        for (Employee emp : list) {
            String breakdown;
            if (emp instanceof FullTimeEmployee ft) {
                breakdown = String.format("Base %,.0f + Bonus %,.0f", ft.getBasicSalary(), ft.getBonus());
            } else if (emp instanceof PartTimeEmployee pt) {
                breakdown = String.format("%,.0f/hr × %,.1f hrs", pt.getHourlyRate(), pt.getHoursWorked());
            } else {
                breakdown = "-";
            }

            employeeTableModel.addRow(new Object[]{
                emp.getId(),
                emp.getFullName(),
                emp.getAge(),
                emp.getDepartment(),
                emp.getPosition(),
                emp.getEmployeeType(),
                breakdown,
                String.format("%,.2f", emp.calculateSalary())
            });
        }
        int totalCount = mainFrame.getEmployeeManager().getEmployeeCount();
        String activeDept = getActiveFilterDepartment();
        String scopeSuffix = activeDept.equalsIgnoreCase(ALL_DEPARTMENTS) ? "" : " in " + activeDept;
        tableCountLabel.setText("Showing " + list.size() + " of " + totalCount + " employee(s)" + scopeSuffix);
    }

    private String getActiveFilterDepartment() {
        Object item = departmentFilterCombo.getSelectedItem();
        return (item == null) ? ALL_DEPARTMENTS : item.toString().trim();
    }

    private void loadSelectedRowIntoForm() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        int id = (int) employeeTableModel.getValueAt(selectedRow, 0);
        Employee emp = mainFrame.getEmployeeManager().searchEmployeeByID(id);
        if (emp == null) {
            return;
        }

        selectedOldId = emp.getId();
        formModeLabel.setText("Mode: Editing Employee ID #" + selectedOldId);

        idField.setText(String.valueOf(emp.getId()));
        nameField.setText(emp.getFullName());
        ageField.setText(String.valueOf(emp.getAge()));
        positionField.setText(emp.getPosition());

        boolean foundDept = false;
        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
            if (departmentCombo.getItemAt(i).equalsIgnoreCase(emp.getDepartment())) {
                departmentCombo.setSelectedIndex(i);
                foundDept = true;
                break;
            }
        }
        if (!foundDept && emp.getDepartment() != null) {
            departmentCombo.addItem(emp.getDepartment());
            departmentCombo.setSelectedItem(emp.getDepartment());
        }

        if (emp instanceof FullTimeEmployee ft) {
            typeCombo.setSelectedItem(TYPE_FULL_TIME);
            switchSalaryCard();
            basicSalaryField.setText(String.valueOf(ft.getBasicSalary()));
            bonusField.setText(String.valueOf(ft.getBonus()));
            hourlyRateField.setText("");
            hoursWorkedField.setText("");
        } else if (emp instanceof PartTimeEmployee pt) {
            typeCombo.setSelectedItem(TYPE_PART_TIME);
            switchSalaryCard();
            hourlyRateField.setText(String.valueOf(pt.getHourlyRate()));
            hoursWorkedField.setText(String.valueOf(pt.getHoursWorked()));
            basicSalaryField.setText("");
            bonusField.setText("");
        }
    }

    private void clearForm() {
        selectedOldId = null;
        formModeLabel.setText("Mode: Add New Employee");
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
        typeCombo.setSelectedItem(TYPE_FULL_TIME);
        switchSalaryCard();
        employeeTable.clearSelection();
    }

    private Employee validateAndBuildEmployee(boolean isUpdate) {
        String idText = idField.getText().trim();
        String fullName = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String position = positionField.getText().trim();
        String department = (String) departmentCombo.getSelectedItem();
        String empType = (String) typeCombo.getSelectedItem();

        if (idText.isEmpty() || fullName.isEmpty() || ageText.isEmpty() || position.isEmpty()) {
            showValidationError("Please fill in all required fields (ID, Full Name, Age, Position).");
            return null;
        }

        if (department == null || department.trim().isEmpty()) {
            showValidationError("Please select a valid department.");
            return null;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
            if (id <= 0) {
                showValidationError("Employee ID must be a positive integer.");
                return null;
            }
        } catch (NumberFormatException ex) {
            showValidationError("Employee ID must be a valid integer.");
            return null;
        }

        EmployeeManager empManager = mainFrame.getEmployeeManager();
        if (!isUpdate) {
            if (empManager.searchEmployeeByID(id) != null) {
                showValidationError("Employee ID " + id + " already exists. Please use a unique ID.");
                return null;
            }
        } else if (selectedOldId != null && id != selectedOldId && empManager.searchEmployeeByID(id) != null) {
            showValidationError("Employee ID " + id + " is already assigned to another employee.");
            return null;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age <= 0) {
                showValidationError("Employee age must be a valid positive integer.");
                return null;
            }
        } catch (NumberFormatException ex) {
            showValidationError("Employee age must be a valid positive integer.");
            return null;
        }

        if (TYPE_FULL_TIME.equals(empType)) {
            String basicText = basicSalaryField.getText().trim();
            String bonusText = bonusField.getText().trim();
            if (basicText.isEmpty() || bonusText.isEmpty()) {
                showValidationError("Please enter both Basic Salary and Bonus for a Full-Time employee.");
                return null;
            }
            Double basicSalary = parseNonNegativeDouble(basicText, "Basic Salary");
            if (basicSalary == null) {
                return null;
            }
            Double bonus = parseNonNegativeDouble(bonusText, "Bonus");
            if (bonus == null) {
                return null;
            }
            return new FullTimeEmployee(id, fullName, age, department.trim(), position, basicSalary, bonus);

        } else if (TYPE_PART_TIME.equals(empType)) {
            String rateText = hourlyRateField.getText().trim();
            String hoursText = hoursWorkedField.getText().trim();
            if (rateText.isEmpty() || hoursText.isEmpty()) {
                showValidationError("Please enter both Hourly Rate and Hours Worked for a Part-Time employee.");
                return null;
            }
            Double hourlyRate = parseNonNegativeDouble(rateText, "Hourly Rate");
            if (hourlyRate == null) {
                return null;
            }
            Double hoursWorked = parseNonNegativeDouble(hoursText, "Hours Worked");
            if (hoursWorked == null) {
                return null;
            }
            return new PartTimeEmployee(id, fullName, age, department.trim(), position, hourlyRate, hoursWorked);
        }

        showValidationError("Unsupported employee type selected.");
        return null;
    }

    private Double parseNonNegativeDouble(String raw, String fieldName) {
        try {
            double val = Double.parseDouble(raw);
            if (!Double.isFinite(val) || val < 0) {
                showValidationError(fieldName + " must be a valid non-negative number.");
                return null;
            }
            return val;
        } catch (NumberFormatException ex) {
            showValidationError(fieldName + " must be a valid numeric value.");
            return null;
        }
    }

    private void handleAddEmployee() {
        Employee newEmp = validateAndBuildEmployee(false);
        if (newEmp == null) {
            return;
        }

        try {
            boolean added = mainFrame.getEmployeeManager().addEmployee(newEmp);
            if (!added) {
                showValidationError("Could not add employee (duplicate ID rejected).");
                return;
            }
            resetSearchAndFilter();
            clearForm();
            JOptionPane.showMessageDialog(
                    this,
                    "Employee added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            handleCsvSaveFailure(ex);
        }
    }

    private void handleUpdateEmployee() {
        if (selectedOldId == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an employee from the table before updating.",
                    "No Employee Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Employee updatedEmp = validateAndBuildEmployee(true);
        if (updatedEmp == null) {
            return;
        }

        try {
            boolean updated = mainFrame.getEmployeeManager().updateEmployee(selectedOldId, updatedEmp);
            if (!updated) {
                showValidationError("Could not update employee. Verify the selected record and unique ID.");
                return;
            }
            resetSearchAndFilter();
            clearForm();
            JOptionPane.showMessageDialog(
                    this,
                    "Employee updated successfully and saved to CSV!",
                    "Employee Updated",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            handleCsvSaveFailure(ex);
        }
    }

    private void handleDeleteEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        Integer targetId = null;
        if (selectedRow >= 0) {
            targetId = (int) employeeTableModel.getValueAt(selectedRow, 0);
        } else if (selectedOldId != null) {
            targetId = selectedOldId;
        }

        if (targetId == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an employee from the table before deleting.",
                    "No Employee Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Employee target = mainFrame.getEmployeeManager().searchEmployeeByID(targetId);
        String displayName = (target != null) ? target.getFullName() + " (ID: " + targetId + ")" : "ID: " + targetId;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete employee " + displayName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean deleted = mainFrame.getEmployeeManager().deleteEmployee(targetId);
            if (deleted) {
                resetSearchAndFilter();
                clearForm();
                JOptionPane.showMessageDialog(
                        this,
                        "Employee deleted successfully and CSV updated.",
                        "Deleted",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (IllegalStateException ex) {
            handleCsvSaveFailure(ex);
        }
    }

    /**
     * Searches strictly within the currently selected department filter.
     * If an ID/Name exists only in another department, reports it as not found in this department.
     */
    private void handleSearch() {
        String query = searchInputField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter an Employee ID or Name to search.",
                    "Empty Search Query",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        EmployeeManager empManager = mainFrame.getEmployeeManager();
        String selectedDept = getActiveFilterDepartment();
        boolean scopedToDept = !selectedDept.equalsIgnoreCase(ALL_DEPARTMENTS);

        // Only look at employees inside the currently selected department
        ArrayList<Employee> departmentEmployees = scopedToDept
                ? empManager.searchByDepartment(selectedDept)
                : empManager.getAllEmployees();

        ArrayList<Employee> matches = new ArrayList<>();
        String mode = String.valueOf(searchCriteriaCombo.getSelectedItem());

        if ("By ID".equals(mode)) {
            int searchId;
            try {
                searchId = Integer.parseInt(query);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid integer Employee ID.",
                        "Invalid Search ID",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            for (Employee emp : departmentEmployees) {
                if (emp.getId() == searchId) {
                    matches.add(emp);
                    break;
                }
            }

            populateTable(matches);
            if (matches.isEmpty()) {
                String message = scopedToDept
                        ? "Employee ID " + searchId + " was not found in the " + selectedDept + " department."
                        : "Employee ID " + searchId + " was not found.";
                JOptionPane.showMessageDialog(
                        this,
                        message,
                        "Not Found",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } else {
            String lowerQuery = query.toLowerCase();
            for (Employee emp : departmentEmployees) {
                if (emp.getFullName().toLowerCase().contains(lowerQuery)) {
                    matches.add(emp);
                }
            }

            populateTable(matches);
            if (matches.isEmpty()) {
                String message = scopedToDept
                        ? "No employee matching \"" + query + "\" was found in the " + selectedDept + " department."
                        : "No employee matching \"" + query + "\" was found.";
                JOptionPane.showMessageDialog(
                        this,
                        message,
                        "Not Found",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }

    private void handleDepartmentFilter(boolean notifyIfEmpty) {
        searchInputField.setText("");
        String selectedDept = getActiveFilterDepartment();
        if (selectedDept.equalsIgnoreCase(ALL_DEPARTMENTS)) {
            populateTable(mainFrame.getEmployeeManager().getAllEmployees());
            return;
        }

        ArrayList<Employee> filtered = mainFrame.getEmployeeManager().searchByDepartment(selectedDept);
        populateTable(filtered);
        if (notifyIfEmpty && filtered.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No employees are currently assigned to the " + selectedDept + " department.",
                    "No Matching Employees",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void resetSearchAndFilter() {
        searchInputField.setText("");
        if (departmentFilterCombo.getItemCount() > 0) {
            departmentFilterCombo.setSelectedIndex(0);
        }
        reloadDepartmentDropdowns();
        populateTable(mainFrame.getEmployeeManager().getAllEmployees());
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