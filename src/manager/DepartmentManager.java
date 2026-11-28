package manager;

import model.Department;
import filehandling.DepartmentFileHandler;
import java.util.ArrayList;

public class DepartmentManager {
    private ArrayList<Department> departments;

    public DepartmentManager() {
        departments = DepartmentFileHandler.loadDepartments();
        if (departments.isEmpty() && !new java.io.File("data/departments.csv").exists()) {
            departments.add(new Department(1, "IT"));
            departments.add(new Department(2, "Human Resources"));
            departments.add(new Department(3, "Finance"));
            departments.add(new Department(4, "Marketing"));
            departments.add(new Department(5, "Sales"));
            save();
        }
    }

    public boolean addDepartment(Department department) {
        if (department == null || searchDepartmentByID(department.getDepartmentID()) != null
                || searchDepartmentByName(department.getDepartmentName()) != null) return false;
        departments.add(department);
        save();
        return true;
    }

    public ArrayList<Department> getAllDepartments() {
        return new ArrayList<>(departments);
    }

    public Department searchDepartmentByID(int id) {
        for (Department d : departments) if (d.getDepartmentID() == id) return d;
        return null;
    }

    public Department searchDepartmentByName(String name) {
        if (name == null) return null;
        for (Department d : departments)
            if (d.getDepartmentName().equalsIgnoreCase(name.trim())) return d;
        return null;
    }

    public boolean deleteDepartment(int id) {
        Department d = searchDepartmentByID(id);
        if (d == null) return false;
        departments.remove(d);
        save();
        return true;
    }

    public int getDepartmentCount() { return departments.size(); }

    private void save() { DepartmentFileHandler.saveDepartments(departments); }
}
