# EmployeeSystemProject

NetBeans Java with Ant project. Contains the six supplied Java classes, with package/import declarations adjusted to match their folders. No new Java implementation is included.

## Open in NetBeans

Choose File > Open Project, select `/home/belal/Downloads/EmployeeSystemProject`, and click Open Project. Expand Source Packages to see the classes.

## Packages

- model: Employee, FullTimeEmployee, PartTimeEmployee, Department.
- manager: EmployeeManager, DepartmentManager.
- filehandling: empty folder reserved for Member 3.
- gui: empty folder reserved for Member 4.
- app: empty folder reserved for the eventual Main class.

Empty package folders may not appear in NetBeans until a Java class is added. Right-click Source Packages > New > Java Class and enter the desired package when ready.

`data/` is reserved for saved records. `docs/` is reserved for UML and screenshots. `nbproject/` and `build.xml` contain NetBeans build settings. Java source/target is 25, matching the installed JDK and existing local NetBeans projects.

## Current status

The supplied managers refer to EmployeeFileHandler and DepartmentFileHandler, which have not been implemented. NetBeans will therefore show unresolved references until Member 3 adds them. There is no main class yet, so the application is not runnable. These are expected unfinished parts, not project setup errors.

The original six files in Downloads are unchanged.
