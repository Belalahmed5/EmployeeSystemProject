package gui;

import gui.Theme.GlassCardPanel;
import gui.Theme.GlassTextField;
import gui.Theme.GradientPillButton;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import manager.DepartmentManager;
import model.Department;

// Departments can be added, viewed and deleted without changing employee records.
public class DepartmentPanel extends JPanel {
    private final MainFrame mainFrame;
    private GlassTextField deptIdField;
    private GlassTextField deptNameField;
    private DefaultTableModel departmentTableModel;
    private JTable departmentTable;

    public DepartmentPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setOpaque(false);
        setLayout(new BorderLayout(12, 0));
        add(createFormCard(), BorderLayout.WEST);
        add(createDirectoryCard(), BorderLayout.CENTER);
        refreshData();
    }

    private GlassCardPanel createFormCard() {
        GlassCardPanel card = new GlassCardPanel(24);
        card.setPreferredSize(new Dimension(295, 0));
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.add(title("Department Form"), BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        deptIdField = new GlassTextField("e.g. 6", GlassTextField.IconType.NONE);
        deptNameField = new GlassTextField("e.g. Engineering", GlassTextField.IconType.NONE);
        addField(fields, "Department ID *", deptIdField);
        addField(fields, "Department Name *", deptNameField);
        JLabel hint = new JLabel("<html>IDs and names must be unique.<br>"
                + "Delete a department only after<br>reassigning its employees.</html>");
        hint.setForeground(Theme.TEXT_MUTED);
        fields.add(hint);
        card.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 8));
        buttons.setOpaque(false);
        GradientPillButton add = new GradientPillButton("Add", true);
        add.addActionListener(e -> handleAddDepartment());
        GradientPillButton clear = new GradientPillButton("Clear / New Form", false);
        clear.addActionListener(e -> clearForm());
        buttons.add(add);
        buttons.add(clear);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private GlassCardPanel createDirectoryCard() {
        GlassCardPanel card = new GlassCardPanel(24);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.add(title("Departments Directory"), BorderLayout.NORTH);
        departmentTableModel = new DefaultTableModel(new String[]{"Department ID", "Department Name"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        departmentTable = new JTable(departmentTableModel);
        departmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(departmentTable);
        Theme.styleGlassTable(departmentTable, scroll);
        card.add(scroll, BorderLayout.CENTER);
        GradientPillButton delete = new GradientPillButton("Delete Selected", true);
        delete.addActionListener(e -> handleDeleteDepartment());
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(delete, BorderLayout.EAST);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 17));
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }

    private void addField(JPanel panel, String text, GlassTextField field) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(Theme.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(field);
        panel.add(Box.createRigidArea(new Dimension(0, 14)));
    }

    public final void refreshData() {
        departmentTableModel.setRowCount(0);
        for (Department department : mainFrame.getDepartmentManager().getAllDepartments()) {
            departmentTableModel.addRow(new Object[]{department.getDepartmentID(), department.getDepartmentName()});
        }
    }

    public void clearForm() {
        deptIdField.setText("");
        deptNameField.setText("");
        departmentTable.clearSelection();
    }

    private void handleAddDepartment() {
        String idText = deptIdField.getText().trim();
        String name = deptNameField.getText().trim();
        if (idText.isEmpty() || name.isEmpty()) {
            showError("Please enter both Department ID and Department Name.");
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idText);
            if (id <= 0) {
                showError("Department ID must be a positive integer.");
                return;
            }
        } catch (NumberFormatException ex) {
            showError("Department ID must be a valid integer.");
            return;
        }
        DepartmentManager manager = mainFrame.getDepartmentManager();
        if (manager.searchDepartmentByID(id) != null) {
            showError("Department ID already exists.");
            return;
        }
        if (manager.searchDepartmentByName(name) != null) {
            showError("Department name already exists (case-insensitive).");
            return;
        }
        try {
            if (manager.addDepartment(new Department(id, name))) {
                refreshData();
                clearForm();
                JOptionPane.showMessageDialog(this, "Department added successfully!", "Department Added", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalStateException ex) {
            mainFrame.handleSaveFailure(ex);
        }
    }

    private void handleDeleteDepartment() {
        int row = departmentTable.getSelectedRow();
        if (row < 0) {
            showError("No Department Selected. Select a department before deleting.");
            return;
        }
        int id = (int) departmentTableModel.getValueAt(row, 0);
        Department department = mainFrame.getDepartmentManager().searchDepartmentByID(id);
        // Keep employees assigned to an existing department.
        if (!mainFrame.getEmployeeManager().searchByDepartment(department.getDepartmentName()).isEmpty()) {
            showError("This department has assigned employees and cannot be deleted.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete " + department.getDepartmentName() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (mainFrame.getDepartmentManager().deleteDepartment(id)) {
                refreshData();
                clearForm();
                JOptionPane.showMessageDialog(this, "Department deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalStateException ex) {
            mainFrame.handleSaveFailure(ex);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}
