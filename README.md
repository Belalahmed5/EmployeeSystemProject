# EmployeeSystemProject

Employee management system for Java Programming II, organized as a NetBeans Java project. The Swing GUI starts at `gui.Main`.

## Open in NetBeans

Download or clone the repository, then choose File > Open Project and select the EmployeeSystemProject folder. Use JDK 25, matching the project settings.

## Packages

- model: Employee, FullTimeEmployee, PartTimeEmployee, Department.
- manager: EmployeeManager, DepartmentManager.
- filehandling: EmployeeFileHandler, DepartmentFileHandler.
- gui: login, dashboard, employee and department screens, shared theme and Main.
- app: unused placeholder.

## Saved data

UTF-8 CSV stores employee records in `data/employees.csv` and department records in `data/departments.csv`, relative to the working directory. Files are created on the first save. Missing files start with empty lists; DepartmentManager supplies default departments only when its CSV file is missing. A header-only CSV represents an intentionally empty collection.

Employee columns: `id,fullName,age,department,position,type,basicSalary,bonus,hourlyRate,hoursWorked`. Type is `Full-Time` or `Part-Time`; unused salary columns are empty. Department columns: `departmentID,departmentName`. Text fields support commas, escaped quotation marks and line breaks.

Malformed CSV causes an IllegalStateException rather than an empty-list fallback. Saves use a temporary file followed by atomic replacement; unsupported atomic moves fail without replacing the previous file. Run only one application instance against these files. Old .dat files are not CSV and cannot simply be renamed; if only a legacy file exists, loading stops so records are not silently ignored.

The GUI catches save errors and reloads both managers before accepting more edits. If either reload fails, it closes the dashboard and returns to login. Managers themselves still change memory before saving; callers outside the GUI must handle recovery too.

## Remaining team deliverables

Complete the UML diagram, group members' IDs, screenshots and submission package before submission.


## Run and test

Use **Clean and Build Project**, then **Run Project** in NetBeans (main class `gui.Main`).
Login: username `admin`, password `123`. Close an already-running application before restarting it to load changed classes.

The GUI keeps login/logout, welcome/navigation, employee add/view/update/delete,
ID/name search, department filtering, both salary types, and department add/view/delete.
Optional statistics, duplicate dashboard tables, department rename/search/preview,
password visibility toggle and manual CSV reload were removed. The existing theme is preserved.
Employee inputs scroll vertically when the window is short; search and filter controls use separate rows.

Run tests from the project folder:

```bash
python3 tests/run_persistence_tests.py
python3 tests/run_gui_tests.py
```

Both use temporary data rather than project CSV files. GUI tests need a Linux desktop
with `DISPLAY`, Python 3, JDK 25 and a non-root user for permission tests. They open
and close their own windows. Results and screenshots are in `docs/gui-test-results`.
