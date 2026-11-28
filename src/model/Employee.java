package model;

import java.io.Serializable;

public abstract class Employee implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String fullName;
    private int age;
    private String department;
    private String position;

    public Employee(int id, String fullName, int age, String department, String position) {
        this.id = id;
        this.fullName = fullName;
        this.age = age;
        this.department = department;
        this.position = position;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public int getAge() { return age; }
    public String getDepartment() { return department; }
    public String getPosition() { return position; }

    public void setId(int id) { this.id = id; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setAge(int age) { this.age = age; }
    public void setDepartment(String department) { this.department = department; }
    public void setPosition(String position) { this.position = position; }

    public abstract double calculateSalary();
    public abstract String getEmployeeType();

    @Override
    public String toString() {
        return id + " - " + fullName;
    }
}
