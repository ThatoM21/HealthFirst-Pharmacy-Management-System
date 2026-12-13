import db.DatabaseConnection;
import java.sql.Connection;

public class TestingConnection {

    static void main(String[] args) {

        try {

            Connection connection = DatabaseConnection.getConnection();

            System.out.println("database connected successfully!");

            connection.close();

        } catch (Exception e) {

            System.out.println("database connection failed!");

            e.printStackTrace();
        }
    }
}