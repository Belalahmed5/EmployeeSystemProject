package filehandling;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import model.Department;

public class DepartmentFileHandler {

    private static final String FILE_NAME = "data/departments.dat";

    public static void saveDepartments(ArrayList<Department> departments) {
        File folder = new File("data");

        if (!folder.exists()) {
            folder.mkdir();
        }

        try (ObjectOutputStream output = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {

            output.writeObject(departments);

        } catch (IOException e) {
            System.out.println("Error saving departments: " + e.getMessage());
        }
    }

    public static ArrayList<Department> loadDepartments() {
        try (ObjectInputStream input = new ObjectInputStream(
                new FileInputStream(FILE_NAME))) {

            return (ArrayList<Department>) input.readObject();

        } catch (FileNotFoundException e) {
            return new ArrayList<>();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading departments: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
