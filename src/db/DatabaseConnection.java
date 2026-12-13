package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // database connection details
    // change the port number to your own
    private static final String URL = "jdbc:mysql://localhost:3306/healthFirst_pims";

    private static final String USER = "root";

    // enter the required mysql password or leave blank if there is not a password
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
