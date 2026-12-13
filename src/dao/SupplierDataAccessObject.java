package dao;
import model.Supplier;
import db.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class SupplierDataAccessObject {

    /*
    Get all the medicine suppliers
    */
    public ArrayList<Supplier> getAllSuppliers(){

        ArrayList<Supplier> list = new ArrayList<>();

        String sql = "SELECT * FROM suppliers " + "ORDER BY supplier_id";

        try (Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(
                        new Supplier(
                                rs.getInt("supplier_id"),
                                rs.getString("name"),
                                rs.getString("contact_person"),
                                rs.getString("phone"),
                                rs.getString("email"),
                                rs.getString("address")
                        )
                );
            }
        } catch (SQLException e) {

            System.out.println("supplier error: " + e.getMessage());
        }
        return list;

    }

    /*
    Add a new supplier
    */
    public boolean addSupplier(Supplier s) {

        String sql = "INSERT INTO suppliers " +
                "(name, contact_person, phone, email, address) " +
                "VALUES (?, ?, ?, ?, ?)";

        /*"INSERT INTO suppliers " + "(name, contact_person, phone, " +
                "email, address) " + "VALUES (?, ?, ?, ?)";*/

        try (Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getName());
            ps.setString(2, s.getContactPerson());
            ps.setString(3, s.getPhone());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getAddress());

            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Add supplier error: " + e.getMessage());
            return false;
        }

    }

    /*
    Update the supplier information
    */
    public boolean updateSupplier(Supplier s) {

        String sql = "UPDATE suppliers SET " + "name = ?, " + "contact_person = ?, " +
                "phone = ?, " + "email = ?, " + "address = ? " + "WHERE supplier_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getName());
            ps.setString(2, s.getContactPerson());
            ps.setString(3, s.getPhone());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getAddress());
            ps.setInt(6, s.getSupplierId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update supplier information error: " + e.getMessage());
            return false;
        }

    }

    /*
    Delete supplier information
    */
    public boolean deleteSupplier(int id){

        String sql = "DELETE FROM suppliers " + "WHERE supplier_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("DELETE supplier error: " + e.getMessage());
            return false;
        }
    }

}
