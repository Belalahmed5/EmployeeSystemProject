import filehandling.DepartmentFileHandler;
import filehandling.EmployeeFileHandler;
import manager.DepartmentManager;
import manager.EmployeeManager;
import model.Department;
import model.Employee;
import model.FullTimeEmployee;
import model.PartTimeEmployee;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;

// Run only through run_persistence_tests.py, which supplies an isolated working folder.
public class PersistenceTest {
    private static final Path EMP = Path.of("data/employees.csv");
    private static final Path DEP = Path.of("data/departments.csv");
    private static final String EH = "id,fullName,age,department,position,type,basicSalary,bonus,hourlyRate,hoursWorked\n";
    private static final String DH = "departmentID,departmentName\n";
    private static final String TEXT = "أحمد, \"Ali\"\r\nSecond line\rThird\nFourth";

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static ArrayList<Employee> employees() {
        ArrayList<Employee> list = new ArrayList<>();
        list.add(new FullTimeEmployee(10, TEXT, 29, TEXT, TEXT, 15000.25, 2000.5));
        list.add(new PartTimeEmployee(20, "Mona", 24, "IT", "Tester", 100.25, 80.5));
        return list;
    }

    private static ArrayList<Department> departments() {
        ArrayList<Department> list = new ArrayList<>();
        list.add(new Department(5, TEXT));
        list.add(new Department(6, "IT"));
        return list;
    }

    private static void verifyEmployees(ArrayList<Employee> list) {
        check(list.size() == 2, "Employee count");
        Employee e = list.get(0);
        check(e instanceof FullTimeEmployee && e.getId() == 10 && e.getAge() == 29,
                "Full-time identity and type");
        check(e.getFullName().equals(TEXT) && e.getDepartment().equals(TEXT)
                && e.getPosition().equals(TEXT), "All full-time text fields");
        FullTimeEmployee f = (FullTimeEmployee) e;
        check(f.getBasicSalary() == 15000.25 && f.getBonus() == 2000.5
                && f.calculateSalary() == 17000.75, "Full-time salary fields");
        e = list.get(1);
        check(e instanceof PartTimeEmployee && e.getId() == 20 && e.getAge() == 24
                && e.getFullName().equals("Mona") && e.getDepartment().equals("IT")
                && e.getPosition().equals("Tester"), "All part-time fields");
        PartTimeEmployee p = (PartTimeEmployee) e;
        check(p.getHourlyRate() == 100.25 && p.getHoursWorked() == 80.5
                && p.calculateSalary() == 100.25 * 80.5, "Part-time salary fields");
    }

    // Check that rejection leaves every previous byte intact.
    private static void rejectEmployees(ArrayList<Employee> list) throws Exception {
        byte[] before = Files.readAllBytes(EMP);
        boolean rejected = false;
        try { EmployeeFileHandler.saveEmployees(list); }
        catch (IllegalStateException e) { rejected = true; }
        check(rejected, "Expected employee save rejection");
        check(Arrays.equals(before, Files.readAllBytes(EMP)), "Employee file changed on failure");
    }

    private static void rejectDepartments(ArrayList<Department> list) throws Exception {
        byte[] before = Files.readAllBytes(DEP);
        boolean rejected = false;
        try { DepartmentFileHandler.saveDepartments(list); }
        catch (IllegalStateException e) { rejected = true; }
        check(rejected, "Expected department save rejection");
        check(Arrays.equals(before, Files.readAllBytes(DEP)), "Department file changed on failure");
    }

    private static void expectLoadFailure(boolean employee) {
        boolean rejected = false;
        try {
            if (employee) EmployeeFileHandler.loadEmployees();
            else DepartmentFileHandler.loadDepartments();
        } catch (IllegalStateException e) { rejected = true; }
        check(rejected, "Expected load failure, not an empty list");
    }

    private static void invalidSaves() throws Exception {
        EmployeeFileHandler.saveEmployees(employees());
        DepartmentFileHandler.saveDepartments(departments());
        rejectEmployees(null);
        ArrayList<Employee> list = employees(); list.add(null); rejectEmployees(list);
        list = employees(); list.add(list.get(0)); rejectEmployees(list);
        list = employees(); list.get(0).setFullName(null); rejectEmployees(list);
        list = employees(); list.get(0).setDepartment(" "); rejectEmployees(list);
        list = employees(); list.get(0).setPosition(""); rejectEmployees(list);
        list = employees(); list.get(0).setAge(0); rejectEmployees(list);
        double[] invalid = {-1, Double.NaN, Double.POSITIVE_INFINITY};
        for (double value : invalid) {
            list = employees(); ((FullTimeEmployee) list.get(0)).setBasicSalary(value); rejectEmployees(list);
            list = employees(); ((FullTimeEmployee) list.get(0)).setBonus(value); rejectEmployees(list);
            list = employees(); ((PartTimeEmployee) list.get(1)).setHourlyRate(value); rejectEmployees(list);
            list = employees(); ((PartTimeEmployee) list.get(1)).setHoursWorked(value); rejectEmployees(list);
        }
        list = employees(); list.add(new UnsupportedEmployee()); rejectEmployees(list);
        rejectDepartments(null);
        ArrayList<Department> ds = departments(); ds.add(null); rejectDepartments(ds);
        ds = departments(); ds.add(new Department(6, "Other")); rejectDepartments(ds);
        ds = departments(); ds.add(new Department(7, "it")); rejectDepartments(ds);
        ds = departments(); ds.get(0).setDepartmentName(null); rejectDepartments(ds);
        ds = departments(); ds.get(0).setDepartmentName(" \t"); rejectDepartments(ds);
        // A manager mutates memory before saving; the caller must discard it after failure.
        EmployeeManager manager = new EmployeeManager();
        boolean rejected = false;
        try { manager.addEmployee(new FullTimeEmployee(30, "Bad", 0, "IT", "Dev", 1, 0)); }
        catch (IllegalStateException e) { rejected = true; }
        check(rejected && manager.getEmployeeCount() == 3, "Manager failure propagation");
        verifyEmployees(new EmployeeManager().getAllEmployees());
    }

    private static void corruptedFiles() throws Exception {
        Files.createDirectories(Path.of("data"));
        String row = "10,Ali,29,IT,Dev,Full-Time,100,20,,\n";
        String[] badEmployees = {"", row, "wrong\n", EH + "1,Ali\n", EH + row.trim() + ",extra\n",
            EH + "10,\"Ali,29,IT,Dev,Full-Time,100,20,,\n",
            EH + row.replace("Ali", "Al\"i"), EH + row.replace("Ali", "\"Ali\"x"),
            EH + row.replace("29", "abc"), EH + row.replace("29", "0"),
            EH + row.replace("10,", "2147483648,"), EH + row.replace("Full-Time", "Contract"),
            EH + row.replace("100", "NaN"), EH + row.replace("100", "Infinity"),
            EH + row.replace("100", "-1"), EH + row.replace("100", ""),
            EH + row.replace("Ali", " "), EH + row + row, EH + row.replace(",,\n", ",1,\n"),
            EH + "20,Mona,24,IT,Test,Part-Time,,,bad,80\n", EH + "\n"};
        for (String content : badEmployees) {
            Files.writeString(EMP, content, StandardCharsets.UTF_8);
            expectLoadFailure(true); rejectEmployees(employees());
        }
        String[] badDepartments = {"", "1,IT\n", "wrong\n", DH + "1\n", DH + "1,IT,extra\n",
            DH + "x,IT\n", DH + "1,\n", DH + "1, \n", DH + "1,\"IT\n",
            DH + "1,I\"T\n", DH + "1,\"IT\"x\n", DH + "1,IT\n1,HR\n", DH + "1,IT\n2,it\n"};
        for (String content : badDepartments) {
            Files.writeString(DEP, content, StandardCharsets.UTF_8);
            expectLoadFailure(false); rejectDepartments(departments());
        }
        Files.write(EMP, new byte[] {(byte) 0xc3, (byte) 0x28});
        expectLoadFailure(true); rejectEmployees(employees());
        Files.write(DEP, new byte[] {(byte) 0xc3, (byte) 0x28});
        expectLoadFailure(false); rejectDepartments(departments());
        // Valid unquoted records, CRLF separators, and no final newline also work.
        Files.writeString(EMP, (EH + row).trim().replace("\n", "\r\n"));
        check(EmployeeFileHandler.loadEmployees().size() == 1, "Unquoted CSV/CRLF/EOF");
        Files.writeString(DEP, DH + "1,IT");
        check(DepartmentFileHandler.loadDepartments().size() == 1, "Department EOF");
    }

    public static void main(String[] args) throws Exception {
        check(Files.exists(Path.of(".persistence-test-sandbox")), "Use the isolated test runner");
        String mode = args[0];
        switch (mode) {
            case "first":
                check(EmployeeFileHandler.loadEmployees().isEmpty(), "Missing employees");
                check(DepartmentFileHandler.loadDepartments().isEmpty(), "Missing departments");
                check(new EmployeeManager().getEmployeeCount() == 0, "First employee manager");
                check(new DepartmentManager().getDepartmentCount() == 5, "Default departments");
                break;
            case "seed":
                EmployeeFileHandler.saveEmployees(employees());
                DepartmentFileHandler.saveDepartments(departments());
                verifyEmployees(EmployeeFileHandler.loadEmployees());
                break;
            case "verify":
                verifyEmployees(new EmployeeManager().getAllEmployees());
                ArrayList<Department> ds = new DepartmentManager().getAllDepartments();
                check(ds.size() == 2 && ds.get(0).getDepartmentID() == 5
                    && ds.get(0).getDepartmentName().equals(TEXT)
                    && ds.get(1).getDepartmentID() == 6 && ds.get(1).getDepartmentName().equals("IT"), "Department fields");
                break;
            case "update":
                EmployeeManager em = new EmployeeManager();
                check(em.updateEmployee(10, new PartTimeEmployee(11, TEXT, 35, "HR", TEXT, 12.5, 6.5)), "Update result");
                check(em.addEmployee(new FullTimeEmployee(30, "New", 22, "IT", "Dev", 1, 2)), "Add result");
                check(new DepartmentManager().addDepartment(new Department(8, "HR")), "Department add");
                break;
            case "updated":
                em = new EmployeeManager();
                Employee e = em.searchEmployeeByID(11);
                check(em.getEmployeeCount() == 3 && em.searchEmployeeByID(10) == null
                    && e instanceof PartTimeEmployee && e.getAge() == 35 && e.getFullName().equals(TEXT)
                    && e.getDepartment().equals("HR") && e.getPosition().equals(TEXT)
                    && ((PartTimeEmployee)e).getHourlyRate() == 12.5
                    && ((PartTimeEmployee)e).getHoursWorked() == 6.5, "Fresh process updated fields");
                check(em.searchEmployeeByID(30) != null, "Fresh process added employee");
                check(new DepartmentManager().searchDepartmentByID(8) != null, "Fresh department add");
                break;
            case "delete":
                check(new EmployeeManager().deleteEmployee(11), "Delete employee");
                check(new DepartmentManager().deleteDepartment(8), "Delete department");
                break;
            case "deleted":
                em = new EmployeeManager();
                check(em.getEmployeeCount() == 2 && em.searchEmployeeByID(11) == null, "Fresh employee delete");
                check(new DepartmentManager().getDepartmentCount() == 2
                    && new DepartmentManager().searchDepartmentByID(8) == null, "Fresh department delete");
                break;
            case "empty":
                em = new EmployeeManager();
                for (Employee record : em.getAllEmployees()) check(em.deleteEmployee(record.getId()), "Delete all employees");
                DepartmentManager dm = new DepartmentManager();
                for (Department record : dm.getAllDepartments()) check(dm.deleteDepartment(record.getDepartmentID()), "Delete all departments");
                break;
            case "emptied":
                check(new EmployeeManager().getEmployeeCount() == 0, "Empty employee restart");
                check(new DepartmentManager().getDepartmentCount() == 0, "Empty department restart");
                check(Files.readString(EMP).trim().equals(EH.trim()), "Employee header retained");
                check(Files.readString(DEP).trim().equals(DH.trim()), "Department header retained");
                break;
            case "invalid": invalidSaves(); break;
            case "corrupt": corruptedFiles(); break;
            case "read-error": expectLoadFailure(true); expectLoadFailure(false); break;
            case "write-error": rejectEmployees(employees()); rejectDepartments(departments()); break;
            default: throw new AssertionError("Unknown test mode");
        }
        System.out.println("PASSED: " + mode);
    }

    private static class UnsupportedEmployee extends Employee {
        UnsupportedEmployee() { super(99, "Unknown", 20, "IT", "Dev"); }
        public double calculateSalary() { return 0; }
        public String getEmployeeType() { return "Contract"; }
    }
}
