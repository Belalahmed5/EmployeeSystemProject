package filehandling;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import model.Employee;

public class EmployeeFileHandler {

    private static final String FILE_NAME = "data/employees.dat";

    public static void saveEmployees(ArrayList<Employee> employees) {
        File folder = new File("data");

        if (!folder.exists()) {
            folder.mkdir();
        }

        try (ObjectOutputStream output = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {

            output.writeObject(employees);

        } catch (IOException e) {
            System.out.println("Error saving employees: " + e.getMessage());
        }
    }

    public static ArrayList<Employee> loadEmployees() {
        try (ObjectInputStream input = new ObjectInputStream(
                new FileInputStream(FILE_NAME))) {

            return (ArrayList<Employee>) input.readObject();

        } catch (FileNotFoundException e) {
            return new ArrayList<>();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading employees: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
