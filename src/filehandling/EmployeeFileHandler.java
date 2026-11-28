package filehandling;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import model.Employee;
import model.FullTimeEmployee;
import model.PartTimeEmployee;

public class EmployeeFileHandler {
    private static final String FILE_NAME = "data/employees.csv";
    private static final String HEADER = "id,fullName,age,department,position,type,basicSalary,bonus,hourlyRate,hoursWorked";

    // Save the whole list; keep the previous file if writing fails.
    public static void saveEmployees(ArrayList<Employee> employees) {
        File file = new File(FILE_NAME);
        File folder = file.getParentFile();
        File temporaryFile = null;
        try {
            if (employees == null) {
                throw new IOException("The employees list cannot be null.");
            }
            // Never replace an existing file that cannot be read correctly.
            loadEmployees();
            if (!folder.isDirectory() && !folder.mkdirs()) {
                throw new IOException("Cannot create the data folder.");
            }
            temporaryFile = File.createTempFile("employees-", ".tmp", folder);
            try (BufferedWriter writer = Files.newBufferedWriter(temporaryFile.toPath(), StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                // Track records already written so duplicate IDs are rejected.
                ArrayList<Employee> validatedRecords = new ArrayList<>();
                for (Employee employee : employees) {
                    if (employee == null) {
                        throw new IOException("A employee cannot be null.");
                    }
                    ArrayList<String> fields = new ArrayList<>();
                    // Keep fields in the same order as the header.
                    fields.add(Integer.toString(employee.getId()));
                    fields.add(employee.getFullName());
                    fields.add(Integer.toString(employee.getAge()));
                    fields.add(employee.getDepartment());
                    fields.add(employee.getPosition());
                    if (employee instanceof FullTimeEmployee) {
                        FullTimeEmployee full = (FullTimeEmployee) employee;
                        fields.add("Full-Time");
                        fields.add(Double.toString(full.getBasicSalary()));
                        fields.add(Double.toString(full.getBonus()));
                        fields.add("");
                        fields.add("");
                    } else if (employee instanceof PartTimeEmployee) {
                        PartTimeEmployee part = (PartTimeEmployee) employee;
                        fields.add("Part-Time");
                        fields.add("");
                        fields.add("");
                        fields.add(Double.toString(part.getHourlyRate()));
                        fields.add(Double.toString(part.getHoursWorked()));
                    } else {
                        throw new IOException("Unsupported employee type.");
                    }
                    Employee record = parseRecord(fields);
                    for (Employee existing : validatedRecords) {
                        if (existing.getId() == record.getId()) {
                            throw new IOException("Duplicate employee record.");
                        }
                    }
                    validatedRecords.add(record);
                    writeRow(writer, fields);
                }
            }
            // Replace the old file only after the complete CSV has been written.
            Files.move(temporaryFile.toPath(), file.toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | IllegalArgumentException | ClassCastException e) {
            throw new IllegalStateException("Could not save employees. Previous data was not replaced.", e);
        } finally {
            if (temporaryFile != null && temporaryFile.exists() && !temporaryFile.delete()) {
                System.err.println("Could not remove temporary file: " + temporaryFile);
            }
        }
    }

    // Read the header, then rebuild an object from each CSV record.
    public static ArrayList<Employee> loadEmployees() {
        File file = new File(FILE_NAME);
        ArrayList<Employee> employees = new ArrayList<>();
        try {
            File folder = file.getParentFile();
            // A broken link is not a missing first-launch file.
            if (Files.isSymbolicLink(folder.toPath()) || Files.isSymbolicLink(file.toPath())) {
                throw new IOException("Symbolic links are not supported for data paths.");
            }
            if (folder.exists() && !folder.isDirectory()) {
                throw new IOException("The data path is not a folder.");
            }
            if (Files.notExists(file.toPath())) {
                if (new File("data/employees.dat").exists()) {
                    throw new IOException("Old .dat records must be converted to CSV first.");
                }
                return employees;
            }
            try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                ArrayList<String> fields = readRow(reader);
                if (fields == null || !fields.equals(Arrays.asList(HEADER.split(",")))) {
                    throw new IOException("Missing or incorrect employees CSV header.");
                }
                while ((fields = readRow(reader)) != null) {
                    Employee record = parseRecord(fields);
                    for (Employee existing : employees) {
                        if (existing.getId() == record.getId()) {
                            throw new IOException("Duplicate employee record.");
                        }
                    }
                    employees.add(record);
                }
            }
            return employees;
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Could not load employees. Saved data was left unchanged.", e);
        }
    }

    // Check the columns and convert CSV text into a Employee object.
    private static Employee parseRecord(ArrayList<String> fields) throws IOException {
        if (fields.size() != 10) {
            throw new IOException("Expected 10 employee fields.");
        }
        for (int i = 0; i < 6; i++) {
            if (fields.get(i) == null || fields.get(i).trim().isEmpty()) {
                throw new IOException("Required employee fields cannot be empty.");
            }
        }
        int id = Integer.parseInt(fields.get(0));
        int age = Integer.parseInt(fields.get(2));
        if (age <= 0) {
            throw new IOException("Age must be positive.");
        }
        String type = fields.get(5);
        if (type.equals("Full-Time") && fields.get(8).isEmpty() && fields.get(9).isEmpty()) {
            return new FullTimeEmployee(id, fields.get(1), age, fields.get(3), fields.get(4),
                    readAmount(fields.get(6)), readAmount(fields.get(7)));
        }
        if (type.equals("Part-Time") && fields.get(6).isEmpty() && fields.get(7).isEmpty()) {
            return new PartTimeEmployee(id, fields.get(1), age, fields.get(3), fields.get(4),
                    readAmount(fields.get(8)), readAmount(fields.get(9)));
        }
        throw new IOException("Invalid employee type or salary columns.");
    }

    // Salary values and working hours must be finite, non-negative numbers.
    private static double readAmount(String text) throws IOException {
        double value = Double.parseDouble(text);
        if (!Double.isFinite(value) || value < 0) {
            throw new IOException("Invalid salary or hours.");
        }
        return value;
    }

    // Quotes protect commas, quotation marks and line breaks inside a field.
    private static void writeRow(BufferedWriter writer, ArrayList<String> fields) throws IOException {
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                writer.write(',');
            }
            String value = fields.get(i);
            if (value == null) {
                throw new IOException("A field cannot be null.");
            }
            writer.write('"');
            // CSV represents a quotation mark by doubling it.
            writer.write(value.replace("\"", "\"\""));
            writer.write('"');
        }
        writer.newLine();
    }

    // Read one complete CSV record, including insideQuotes fields spanning several lines.
    private static ArrayList<String> readRow(BufferedReader reader) throws IOException {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;
        boolean quoteClosed = false;
        boolean hasCharacters = false;
        int character;
        while ((character = reader.read()) != -1) {
            char c = (char) character;
            hasCharacters = true;
            if (insideQuotes) {
                if (c == '"') {
                    // Look ahead: two quotes represent one quote in the text.
                    reader.mark(1);
                    if (reader.read() == '"') {
                        field.append('"');
                    }
                    else {
                        reader.reset();
                        insideQuotes = false;
                        quoteClosed = true;
                    }
                } else {
                    field.append(c);
                }
            } else if (c == ',' || c == '\n' || c == '\r') {
                fields.add(field.toString());
                field.setLength(0);
                quoteClosed = false;
                if (c != ',') {
                    if (c == '\r') {
                        // Treat a Windows CR + LF line ending as one separator.
                        reader.mark(1);
                        if (reader.read() != '\n') {
                            reader.reset();
                        }
                    }
                    return fields;
                }
            } else if (c == '"' && field.length() == 0 && !quoteClosed) {
                insideQuotes = true;
            } else {
                if (c == '"' || quoteClosed) {
                    throw new IOException("Invalid CSV quotation marks.");
                }
                field.append(c);
            }
        }
        if (insideQuotes) {
            throw new IOException("Unclosed CSV quotation marks.");
        }
        if (!hasCharacters) {
            return null;
        }
        fields.add(field.toString());
        return fields;
    }
}
