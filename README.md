# EmployeeSystemProject

Employee management system for Java Programming II, organized as a NetBeans Java project. The GUI and application Main class will be added by Member 4.

## Open in NetBeans

Download or clone the repository, then choose File > Open Project and select the EmployeeSystemProject folder. Use JDK 25, matching the project settings.

## Packages

- model: Employee, FullTimeEmployee, PartTimeEmployee, Department.
- manager: EmployeeManager, DepartmentManager.
- filehandling: EmployeeFileHandler, DepartmentFileHandler.
- gui and app: reserved for Member 4.

## Saved data

UTF-8 CSV stores employee records in `data/employees.csv` and department records in `data/departments.csv`, relative to the working directory. Files are created on the first save. Missing files start with empty lists; DepartmentManager supplies default departments only when its CSV file is missing. A header-only CSV represents an intentionally empty collection.

Employee columns: `id,fullName,age,department,position,type,basicSalary,bonus,hourlyRate,hoursWorked`. Type is `Full-Time` or `Part-Time`; unused salary columns are empty. Department columns: `departmentID,departmentName`. Text fields support commas, escaped quotation marks and line breaks.

Malformed CSV causes an IllegalStateException rather than an empty-list fallback. Saves use a temporary file followed by atomic replacement; unsupported atomic moves fail without replacing the previous file. Run only one application instance against these files. Old .dat files are not CSV and cannot simply be renamed; if only a legacy file exists, loading stops so records are not silently ignored.

The future GUI must catch persistence exceptions and show an error. Existing managers change memory before saving, so after a failed save reload the affected manager before allowing further edits.

## Remaining team deliverables

Member 4 must supply the GUI, login and application entry point. Complete the UML diagram, group members' IDs, login details, screenshots and final application run instructions before submission.
