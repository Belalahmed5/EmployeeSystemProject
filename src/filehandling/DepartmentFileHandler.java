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
import model.Department;

public class DepartmentFileHandler {
    private static final String FILE_NAME = "data/departments.csv";
    private static final String HEADER = "departmentID,departmentName";

    // Save the whole list; keep the previous file if writing fails.
    public static void saveDepartments(ArrayList<Department> departments) {
        File file = new File(FILE_NAME);
        File folder = file.getParentFile();
        File temporaryFile = null;
        try {
            if (departments == null) {
                throw new IOException("The departments list cannot be null.");
            }
            // Never replace an existing file that cannot be read correctly.
            loadDepartments();
            if (!folder.isDirectory() && !folder.mkdirs()) {
                throw new IOException("Cannot create the data folder.");
            }
            temporaryFile = File.createTempFile("departments-", ".tmp", folder);
            try (BufferedWriter writer = Files.newBufferedWriter(temporaryFile.toPath(), StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                // Track records already written so duplicate IDs are rejected.
                ArrayList<Department> validatedRecords = new ArrayList<>();
                for (Department department : departments) {
                    if (department == null) {
                        throw new IOException("A department cannot be null.");
                    }
                    ArrayList<String> fields = new ArrayList<>();
                    fields.add(Integer.toString(department.getDepartmentID()));
                    fields.add(department.getDepartmentName());
                    Department record = parseRecord(fields);
                    for (Department existing : validatedRecords) {
                        if (existing.getDepartmentID() == record.getDepartmentID()
                                || existing.getDepartmentName().equalsIgnoreCase(record.getDepartmentName())) {
                            throw new IOException("Duplicate department record.");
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
            throw new IllegalStateException("Could not save departments. Previous data was not replaced.", e);
        } finally {
            if (temporaryFile != null && temporaryFile.exists() && !temporaryFile.delete()) {
                System.err.println("Could not remove temporary file: " + temporaryFile);
            }
        }
    }

    // Read the header, then rebuild an object from each CSV record.
    public static ArrayList<Department> loadDepartments() {
        File file = new File(FILE_NAME);
        ArrayList<Department> departments = new ArrayList<>();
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
                if (new File("data/departments.dat").exists()) {
                    throw new IOException("Old .dat records must be converted to CSV first.");
                }
                return departments;
            }
            try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                ArrayList<String> fields = readRow(reader);
                if (fields == null || !fields.equals(Arrays.asList(HEADER.split(",")))) {
                    throw new IOException("Missing or incorrect departments CSV header.");
                }
                while ((fields = readRow(reader)) != null) {
                    Department record = parseRecord(fields);
                    for (Department existing : departments) {
                        if (existing.getDepartmentID() == record.getDepartmentID()
                                || existing.getDepartmentName().equalsIgnoreCase(record.getDepartmentName())) {
                            throw new IOException("Duplicate department record.");
                        }
                    }
                    departments.add(record);
                }
            }
            return departments;
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Could not load departments. Saved data was left unchanged.", e);
        }
    }

    // Check the columns and convert CSV text into a Department object.
    private static Department parseRecord(ArrayList<String> fields) throws IOException {
        if (fields.size() != 2) {
            throw new IOException("Expected 2 department fields.");
        }
        if (fields.get(1) == null || fields.get(1).trim().isEmpty()) {
            throw new IOException("Department name cannot be empty.");
        }
        return new Department(Integer.parseInt(fields.get(0)), fields.get(1));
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
