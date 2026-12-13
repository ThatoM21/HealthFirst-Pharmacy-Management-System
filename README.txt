HEALTHFIRST PHARMACY INVENTORY MANAGEMENT SYSTEM (PIMS)

PROGRAMMING 732

APPLICATION OVERVIEW

HealthFirst PIMS is a Java desktop application developed using Java
Swing/AWT and JDBC with a MySQL database.

The system provides role-based access for Administrators and Cashiers.

Administrator Module

- Manage Medicines
- Manage Suppliers
- Manage Users/Cashiers
- View Sales Report
- View Item-Wise Report
- View Low Stock Report
- View Expiry Report

Cashier Module

- Search and view medicines
- Add medicines to the Point of Sale cart
- Set quantities
- Remove items from the cart
- View the running total
- Process sales
- Generate/save/print bills
- View medicine stock information

Cashiers cannot add, edit or delete medicines.

Project Requirements

The application requires:

- Java JDK 17 or newer
- MySQL Server
- MySQL Workbench or another MySQL client
- MySQL Connector/J
- IntelliJ IDEA or NetBeans

The application was developed and tested using IntelliJ IDEA and can
also be opened and run using NetBeans.

Project Structure

src/
|
|-- Admin
|   |-- AdminGUI.java
|   |-- AdminPanel.java
|   |-- MedicinePanel.java
|   `-- SupplierPanel.java
|
|-- auth   -- LoginGUI.java
|
|-- Cashier
|   -- BillGUI.java
|   -- CashierGUI.java
|   -- Checkout.java
|   -- POSPanel.java
|
|-- dao |-- MedicineDataAccessObject.java |   |-- SupplierDataAccessObject.java |   `-- UserDataAccessObject.java
|
|-- db
|   -- DatabaseConnection.java
|
|-- model   |-- User.java |   |-- Medicine.java |   `-- Supplier.java
|
|-- Main.java
|-- TestingConnection.java

Database setup

The application uses a MySQL database named:

healthFirst_pims


The database structure and sample data are provided in:


database.sql


To configure the database:

1. Install and start MySQL Server.

2. Open MySQL Workbench or another MySQL client.

3. Open the supplied database.sql file.

4. Execute the SQL script.

5. Confirm that the following database exists: healthFirst_pims

6. Confirm that the following tables have been created:

   users
   suppliers
   medicines
   sales
   sales_items


Database connection

Database connection settings are located in: src/db/DatabaseConnection.java

The connection contains the following settings:


Host: localhost
Port: 3306
Database: healthFirst_pims
User: root
Password: [configured in DatabaseConnection.java]


If MySQL is running on a different port or uses a different username
or password, update the values in DatabaseConnection.java before
running the application.

For example, the JDBC connection URL is:
jdbc:mysql://localhost:3306/healthFirst_pims


IMPORTANT:
The MySQL server must be running before starting the application.

If the MySQL server is running on port 3306 instead of 3307, update
the port in DatabaseConnection.java accordingly.

MYSQL CONNECTOR/J

The application requires MySQL Connector/J.

The MySQL Connector/J library is a third-party dependency and should
be added to the project.

The Connector/J driver can be downloaded from:

https://dev.mysql.com/downloads/connector/j/

In IntelliJ IDEA, add the Connector/J JAR through:


File
Project Structure
Libraries
Add (+)
Java


if you are using a build system such as Maven, the MySQL
Connector/J dependency can be added to the project's dependencies.

In NetBeans, the Connector/J JAR can be added to the project's
Libraries section.


TESTING THE DATABASE CONNECTION

A TestingConnection.java file is included in the src folder.

This class can be used to verify that the Java application can connect
to the MySQL database.

Run TestingConnection.java.

A successful connection should display a message indicating that the
database connection was successful.

If the connection fails, check:

* MySQL Server is running
* Host is correct
* Port is correct
* Database name is correct
* MySQL username is correct
* MySQL password is correct
* MySQL Connector/J has been added to the project


RUNNING FROM SOURCE

The application can be opened using IntelliJ IDEA or NetBeans.

IntelliJ IDEA:

1. Open the project.
2. Ensure MySQL Connector/J is added as a library/dependency.
3. Ensure MySQL Server is running.
4. Ensure the healthFirst_pims database has been created using
   database.sql.
5. Run Main.java.

NetBeans:

1. Open the project.
2. Ensure MySQL Connector/J is added to the project's Libraries.
3. Ensure MySQL Server is running.
4. Ensure the healthFirst_pims database has been created using
   database.sql.
5. Run Main.java.


DEFAULT LOGIN CREDENTIALS

Administrator:
Username: admin
Password: admin7070

Cashier:
Username: cashier
Password: cashier9166

username: Jacob
Password: cashier5778



.exe version

The submitted Windows executable is intended to provide a packaged
version of the application.

The executable was created from the compiled Java application using
jpackage.

The application still requires access to the configured MySQL
database. The database can be recreated using the supplied
database.sql file.

Reports

The Administrator Reports section contains:

1. Sales Report
   Displays recorded sales information.

2. Item-Wise Report
   Displays quantities sold and revenue for individual medicines.

3. Low Stock Report
   Displays medicines where the quantity in stock is at or below
   the reorder level.

4. Expiry Report
   Displays medicines that are approaching their expiry date.
