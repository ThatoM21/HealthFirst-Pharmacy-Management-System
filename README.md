# HealthFirst Pharmacy Inventory Management System (PIMS)

![Platform](https://img.shields.io/badge/platform-Desktop-2ea44f?style=flat-square&logo=windows&logoColor=white)
![Language](https://img.shields.io/badge/language-Java-orange?style=flat-square&logo=openjdk&logoColor=white)
![UI](https://img.shields.io/badge/UI-Swing%20%2F%20AWT-blue?style=flat-square)
![Database](https://img.shields.io/badge/database-MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)

HealthFirst PIMS is a Java desktop application for managing the everyday inventory and sales workflow of a pharmacy. It connects to a MySQL database and provides separate administrator and cashier experiences: administrators maintain medicine, supplier, and user records and review operational reports, while cashiers use a point-of-sale workflow to record sales and produce receipts. The application is built with Java Swing/AWT and JDBC; it is **not an Android application**.

## Features

### Administrator
- Add, view, update, and delete medicine records.
- Manage supplier information and cashier/user accounts.
- Review sales, item-wise, low-stock, and expiry reports.

### Cashier
- Search and view medicines and current stock information.
- Build a point-of-sale cart, change quantities, and remove items.
- Complete sales and generate, save, or print bills/receipts.
- Cashier access does not include medicine editing or deletion.

## Technology

| Component | Technology |
| --- | --- |
| Platform | Desktop application |
| Language | Java (JDK 17 or newer) |
| User interface | Java Swing / AWT |
| Database access | JDBC |
| Database | MySQL Server |
| JDBC driver | MySQL Connector/J 9.4.0 (included under `lib/`) |
| IDE | IntelliJ IDEA or Apache NetBeans |

## Requirements

- Java Development Kit (JDK) 17 or newer
- MySQL Server (the default connection uses port `3306`)
- An IDE such as IntelliJ IDEA or Apache NetBeans, or a terminal

The repository includes the MySQL Connector/J and its protobuf dependency in `lib/`; no separate driver download should be needed when using those JARs.

## Setup

### 1. Create and populate the database

Start MySQL Server, then execute the provided SQL script using MySQL Workbench or the MySQL command-line client. The script creates `healthFirst_pims`, its tables, and sample users, suppliers, and medicines.

```sh
mysql -u root -p < database.sql
```

If your MySQL `root` account has no password, omit `-p` (or enter a blank password when prompted). The script uses `CREATE DATABASE IF NOT EXISTS`; note that its sample `INSERT` statements will add rows again if you run it repeatedly.

### 2. Configure the database connection

Edit `src/db/DatabaseConnection.java` to match your local MySQL settings:

```java
private static final String URL = "jdbc:mysql://localhost:3306/healthFirst_pims";
private static final String USER = "root";
private static final String PASSWORD = "";
```

The checked-in configuration expects MySQL on `localhost:3306`, user `root`, and an empty password. Change these values if your local setup differs. Keep credentials appropriate for your environment; the included sample configuration is for local development.

### 3. Open and run

**IntelliJ IDEA**
1. Open the repository as a project.
2. Add every JAR in `lib/` as a project library (or ensure the project module includes them on its classpath).
3. Confirm the database is running and configured as above.
4. Run `src/Main.java`.

**Apache NetBeans**
1. Open the project.
2. Add the JAR files in `lib/` to the project libraries/classpath.
3. Confirm the database is running and configured as above.
4. Run `Main.java`.

**Command line** (from the repository root; class files are generated in the ignored `out/` directory):

```sh
mkdir -p out
javac -cp "lib/*" -d out $(find src -name '*.java')
java -cp "out:lib/*" Main
```

On Windows Command Prompt, use `;` rather than `:` in the runtime classpath, and compile the source files from your IDE or use PowerShell's source-file list if needed. The program starts at `Main` and opens the login window. The first run requires the database to be reachable.

### 4. Check the database connection (optional)

Run `src/TestingConnection.java` from your IDE with the same `lib/` dependencies and connection settings. A successful run reports that the connection was established. If it fails, check that MySQL is running, the database script completed, and the URL, port, username, password, and Connector/J classpath are correct.

## Sample login accounts

The SQL script seeds these demonstration users:

| Role | Username | Password |
| --- | --- | --- |
| Administrator | `admin` | `admin7070` |
| Cashier | `cashier` | `cashier9166` |

These credentials are stored as plain text in the supplied sample SQL and are intended only for demonstration. Do not reuse them or expose this sample authentication approach in a production deployment. The older `README.txt` mentions an additional `Jacob` account, but that account is not inserted by the current `database.sql` script.

## Reports

- **Sales Report:** recorded sales and transaction totals.
- **Item-Wise Report:** quantities sold and revenue per medicine.
- **Low Stock Report:** medicines at or below their reorder level.
- **Expiry Report:** medicines and their expiry dates/stock details.

## Project layout

```text
.
├── database.sql             # Schema and demonstration data
├── lib/                     # MySQL Connector/J and required dependency
├── Screenshots/             # Application screenshots and project material
└── src/
    ├── Admin/                # Administrator screens and reports
    ├── Cashier/              # POS and bill/receipt workflow
    ├── auth/                 # Login screen and role routing
    ├── dao/                  # Database access objects
    ├── db/                   # JDBC connection configuration
    ├── model/                # Application data models
    ├── Main.java             # Application entry point
    └── TestingConnection.java
```

## Screenshots

Screenshots of the application are available in the [`Screenshots/`](Screenshots/) directory.
