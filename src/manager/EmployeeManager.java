package manager;

import model.Employee;
import filehandling.EmployeeFileHandler;
import java.util.ArrayList;

public class EmployeeManager {
    private ArrayList<Employee> employees;

    public EmployeeManager() {
        employees = EmployeeFileHandler.loadEmployees();
    }

    public boolean addEmployee(Employee employee) {
        if (employee == null || searchEmployeeByID(employee.getId()) != null) return false;
        employees.add(employee);
        save();
        return true;
    }

    public ArrayList<Employee> getAllEmployees() {
        return new ArrayList<>(employees);
    }

    public Employee searchEmployeeByID(int id) {
        for (Employee e : employees) if (e.getId() == id) return e;
        return null;
    }

    public ArrayList<Employee> searchByName(String name) {
        ArrayList<Employee> result = new ArrayList<>();
        if (name == null) return result;
        for (Employee e : employees)
            if (e.getFullName().toLowerCase().contains(name.trim().toLowerCase())) result.add(e);
        return result;
    }

    public ArrayList<Employee> searchByDepartment(String department) {
        ArrayList<Employee> result = new ArrayList<>();
        if (department == null) return result;
        for (Employee e : employees)
            if (e.getDepartment().equalsIgnoreCase(department.trim())) result.add(e);
        return result;
    }
    
    public boolean updateEmployee(int oldID, Employee updatedEmployee) {
        if (updatedEmployee == null) return false;
        int index = -1;
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId() == oldID) { index = i; break; }
        }
        if (index == -1) return false;

        Employee duplicate = searchEmployeeByID(updatedEmployee.getId());
        if (duplicate != null && updatedEmployee.getId() != oldID) return false;

        employees.set(index, updatedEmployee);
        save();
        return true;
    }

    public boolean deleteEmployee(int id) {
        Employee employee = searchEmployeeByID(id);
        if (employee == null) return false;
        employees.remove(employee);
        save();
        return true;
    }

    public int getEmployeeCount() { return employees.size(); }

    private void save() { EmployeeFileHandler.saveEmployees(employees); }
}
