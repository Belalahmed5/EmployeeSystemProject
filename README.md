<div align="center">

# Employee Management System

**Employee records, departments, and salary calculations in one desktop workspace.**

![Java 25](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![UI: Swing](https://img.shields.io/badge/UI-Swing-6366f1)
![Storage: CSV](https://img.shields.io/badge/Storage-CSV-0f766e)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[Features](#features) · [Screenshots](#screenshots) · [Getting started](#getting-started) · [Architecture](#architecture) · [License](#license)

</div>

![Employee directory showing full-time and part-time employees with calculated salaries](docs/screenshots/employees.png)

A Java Swing application for organizing employee information, managing departments, and calculating full-time and part-time salaries. EMS combines a searchable employee directory with a dark interface, guided forms, and local CSV storage. It runs without a database server or external Java libraries.

## Features

- **Employee directory** — add, view, update, and delete employee records, with confirmation before deletion.
- **Search and filtering** — find employees by ID or partial name and filter by department.
- **Two employment types** — dedicated salary fields for full-time and part-time employees, with calculated totals displayed in EGP.
- **Department management** — add and delete departments with unique IDs and names. The interface prevents deleting departments that still have employees assigned.
- **Input validation** — required fields, duplicate IDs, positive ages, and finite, non-negative salary and hours values are checked.
- **Persistent records** — UTF-8 CSV files retain employee and department data between sessions, including Arabic text and quoted values.
- **Save recovery** — temporary-file writes and atomic replacement protect the previous file; the interface reports failures and reloads saved records.
- **Desktop navigation** — login, dashboard, employee and department screens, and logout in a consistent Swing interface.

### Salary calculations

| Employment type | Calculation |
| --- | --- |
| Full-time | Basic monthly salary + monthly bonus |
| Part-time | Hourly rate × hours worked per month |

## Screenshots

Captured from the running application with fictional demonstration records. Screen appearance may vary with operating system, fonts, and display scaling.

### Dashboard

Navigate between employee and department management.

![EMS dashboard and sidebar navigation](docs/screenshots/dashboard.png)

### Part-time employee editing

Select a record to edit its details, hourly rate, and monthly working hours.

![Part-time employee form and salary breakdown](docs/screenshots/part-time.png)

### Departments

Manage the departments available when assigning employees.

![Department management screen](docs/screenshots/departments.png)

<details>
<summary>View the login screen</summary>

![EMS login screen](docs/screenshots/login.png)

</details>

## Getting started

### Requirements

- **JDK 25**, matching the included project configuration.
- A desktop environment to display the Swing interface.
- **Apache NetBeans** if you prefer running the included IDE project.

### Clone the repository

```bash
git clone https://github.com/Belalahmed5/EmployeeSystemSystem.git
cd EmployeeSystemSystem
```

### Run from a terminal

On Linux or macOS, run these commands from the project directory:

```bash
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes src/model/*.java src/manager/*.java src/filehandling/*.java src/gui/*.java
java -cp build/classes gui.Main
```

### Run with NetBeans

1. Choose **File → Open Project** and select the cloned project folder.
2. Set the project's Java platform to **JDK 25**.
3. Choose **Clean and Build**, then **Run Project**.
4. If prompted for the main class, select `gui.Main`.

Keep the working directory set to the project folder so each run uses the same data files.

### Sign in

| Username | Password |
| --- | --- |
| `admin` | `123` |

These are fixed demonstration credentials. This version provides a local desktop workflow; it does not implement production authentication, user accounts, or role-based access control.

### Typical workflow

1. Sign in and open **Departments** to review or add departments.
2. Open **Employees**, enter the employee's details, and choose an employment type.
3. Enter the applicable salary values and select **Add**.
4. Search or filter the directory, then select a row to update or delete it.
5. Changes are saved automatically after successful operations.

## Architecture

The application separates its Swing screens, management operations, domain models, and file storage.

```mermaid
flowchart LR
    UI["Swing interface\nLogin · Dashboard · Employees · Departments"]
    Managers["Managers\nEmployeeManager · DepartmentManager"]
    Models["Models\nEmployee · FullTimeEmployee\nPartTimeEmployee · Department"]
    Files["File handlers\nCSV validation, loading and saving"]
    CSV[("Local CSV files")]
    UI --> Managers
    Managers --> Models
    Managers --> Files
    Files --> Models
    Files <--> CSV
```

`Employee` defines the shared employee fields and salary contract. `FullTimeEmployee` and `PartTimeEmployee` implement their own salary calculations. Managers hold the employee and department collections; file handlers reconstruct and persist their records. The UI coordinates forms, validation feedback, navigation, and recovery after save errors.

### Technology

| Area | Technology |
| --- | --- |
| Language | Java 25 |
| Interface | Java Swing and AWT |
| Storage | Local UTF-8 CSV files |
| Project tooling | Apache NetBeans / Ant project; direct `javac` build supported |
| Verification | Java test harnesses with Python runners |

## Data storage

| File | Contents |
| --- | --- |
| `data/employees.csv` | Employee details, employment type, and salary inputs |
| `data/departments.csv` | Department IDs and names |

Paths are relative to the working directory. Existing records load after successful login. Without existing data files, the application starts with an empty employee collection and creates five default departments: IT, Human Resources, Finance, Marketing, and Sales. A valid header-only CSV remains an intentionally empty collection.

CSV fields support commas, quotation marks, line breaks, and Unicode text. Invalid or unreadable files produce an error instead of silently resetting the data. Saves write a temporary file before replacing the previous version. If saving fails, the UI attempts to reload the saved data; if recovery fails, it returns to login.

Use **one application instance per data folder**. The application has no concurrent-writer coordination or database transactions. Keep backups of the `data/` folder when working with records you need to retain.

## Project structure

```text
EmployeeSystemSystem/
├── src/
│   ├── gui/              # Screens, navigation, and shared styling
│   ├── model/            # Employee types and department model
│   ├── manager/          # Collection management and search operations
│   └── filehandling/     # CSV loading, validation, and saving
├── data/                 # Persistent employee and department records
├── tests/                # Automated test harnesses and runners
├── docs/
│   ├── screenshots/      # Application screenshots used in this README
│   └── gui-test-results/ # Recorded GUI test evidence
├── nbproject/            # NetBeans project configuration
├── build.xml             # Ant build entry point
└── LICENSE
```

## Testing

The optional test runners require **Python 3** and the JDK:

```bash
python3 tests/run_persistence_tests.py
python3 tests/run_gui_tests.py
```

Both runners use temporary data folders. The GUI suite requires a Linux desktop with `DISPLAY` and a non-root account for filesystem permission checks; it opens its own application windows. Coverage includes employee and department operations, salary calculations, search, validation, persistence, layout, and save-error recovery.

Recorded results and environment-specific limitations are available in the [GUI test report](docs/gui-test-results/report.txt).

## Contributing

Bug reports and improvements are welcome. Open an [issue](https://github.com/Belalahmed5/EmployeeSystemSystem/issues) with reproduction steps, your Java version, and operating system. For changes, create a branch, keep the scope focused, run the relevant tests, and submit a pull request describing the behavior and validation.

## Authors

- [**Belal Ahmed**](https://github.com/Belalahmed5)
- [**Omar Ahmed Fouad**](https://github.com/OmarAhmedFouadEG)

## License

Released under the [MIT License](LICENSE).

Copyright © 2026 Belal Ahmed and Omar Ahmed Fouad.
