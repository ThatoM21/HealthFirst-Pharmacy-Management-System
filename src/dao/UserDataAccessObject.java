package dao;
import db.DatabaseConnection;
import model.User;
import auth.LoginGUI;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class UserDataAccessObject {

    /*
    User Login
    */
    public User login(String username, String password){

        String sql = "SELECT * FROM users " + "Where username = ? AND password = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()){
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("full_name")
                );
            }
        } catch (SQLException e){
            // e.printStackTrace();
            System.out.println("Login error: " + e.getMessage());
        }
        return null;
    }

    /*
    Add a new cashier
    */
    public boolean addUser(String username, String password, String role, String fullName){

        String sql = "INSERT INTO users " + "(username, password, role, full_name) " + "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ps.setString(4, fullName);

            ps.executeUpdate();

            return true;
        } catch (SQLException e) {
            System.out.println("Add cashier error: " + e.getMessage());
            return false;
        }
    }

    /*
    Delete a cashier
    */
    public boolean deleteUser(int id){

        String sql = "DELETE FROM users " + "WHERE user_id = ? AND role = 'Cashier' ";

        try (Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)){

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        }catch (SQLException e) {
            System.out.println("Delete cashier error: " + e.getMessage());
            return false;
        }
    }

    /*
    Return all the cashiers names and id
    */
    public ArrayList<User> getCashiers(){

        ArrayList<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users " + "WHERE role = 'Cashier' " + "ORDER BY user_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while(rs.next()){

                users.add(
                        new User(
                                rs.getInt("user_id"),
                                rs.getString("username"),
                                rs.getString("password"),
                                rs.getString("role"),
                                rs.getString("full_name")
                        )
                );
            }
        } catch (SQLException e) {
            System.out.println("Unable to return users: " + e.getMessage());
        }
        return users;
    }
}


