package dao;

import model.Medicine;
import db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MedicineDataAccessObject {

    // fetches a complete list of every medicine stored in the database
    public ArrayList<Medicine> getAllMedicine(){

        // create an empty list to store all the retrieved medicines
        ArrayList<Medicine> list = new ArrayList<>();

        // sql query to select all rows from the medicines table, ordered by their ID number
        String sql = "SELECT * FROM medicines " + "ORDER BY medicine_id";

        // connect to the database, send the query, and get the resulting database rows
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement  ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // loop through every row returned by the database and convert it into a medicine item
            while (rs.next()){
                list.add(readMedicine(rs));
            }
        } catch (SQLException e) {
            // print an error message if the database query fails
            System.out.println("Medicine error: " + e.getMessage());

        }
        // return the populated list of medicines
        return list;
    }

    public Medicine getMedicine(int id){

        // sql query to find a specific row where the medicine ID matches
        String sql = "SELECT * FROM medicines " + "WHERE medicine_id = ?";

        // insert the target ID into the search query after connecting to the databse
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            // if a matching medicine is found, convert and return its details
            if (rs.next()) {
                return readMedicine(rs);
            }
        } catch (SQLException e) {
            System.out.println("Get medicine error: " + e.getMessage());
        }

        return null;
    }

    // searches for medicines where the search term matches either the medicine name or manufacturer company
    public ArrayList<Medicine> searchMedicine(String search) {

        // create an empty list to hold any matching search results
        ArrayList<Medicine> list = new ArrayList<>();

        // sql query to find medicines where the name or company contains the admin search text
        String sql = "SELECT * FROM medicines " + "WHERE name LIKE ? OR company LIKE ? " + "ORDER BY name";

        // connect to the database and insert the keywords with wildcards
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + search + "%");
            ps.setString(2, "%" + "%" + search + "%");
            ResultSet rs = ps.executeQuery();

            // add each matching medicine row to our results list
            while (rs.next()) {
                list.add(readMedicine(rs));
            }
        } catch (SQLException e) {
            // print an error message if the search fails
            System.out.println("Search error: " + e.getMessage());
        }
        // return the list of search results
        return list;

    }

    // save new medicine entry into the database
    public boolean addMedicine(Medicine m){

        // sql query structure for adding new medicine details into database columns
        String sql = "INSERT INTO medicines" + "( name, company, medicine_type, price, " +
                "quantity_in_stock, reorder_level, " + "expiry_date, supplier_id)" +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        // connect to the database
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getName());
            ps.setString(2, m.getCompany());
            ps.setString(3, m.getMedicineType());
            ps.setDouble(4, m.getPrice());
            ps.setInt(5, m.getQuantityInStock());
            ps.setInt(6, m.getReorderLevel());
            ps.setDate(7, m.getExpiryDate());
            ps.setInt(8, m.getSupplierId());

            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println ("Add medicine error: " + e.getMessage());
            return false;

        }

    }

    // lowers the available stock count in the database when medicine is bought
    public boolean reduceStock (Connection con, int medicineId, int quantity) throws SQLException {

        // sql query to decrease stock only if there is enough inventory remaining
        String sql = "UPDATE medicines " + "SET quantity_in_stock = " + "quantity_in_stock - ? " +
                " WHERE medicine_id = ? " + "AND quantity_in_stock >= ?";

        // send the update command to the database with the target quantity and ID
        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, medicineId);
            ps.setInt(3, quantity);

            // returns true if at least one record was successfully updated
            return ps.executeUpdate() > 0;
        }
    }

    // modifies existing details for a medicine already in the database
    public boolean updateMedicine(Medicine m){

        // sql command to overwrite all fields for a specific medicine record
        String sql = "UPDATE medicines SET " + "name = ?, " + "company = ?, " +
                "medicine_type = ?, " + "price = ?, " + "quantity_in_stock = ?, " +
                "reorder_level = ?, " + "expiry_date = ?, " + "supplier_id = ? " + "WHERE medicine_id = ?";

        // connect to the database and populate the query with updated medicine values
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getName());
            ps.setString(2, m.getCompany());
            ps.setString(3, m.getMedicineType());
            ps.setDouble(4, m.getPrice());
            ps.setInt(5, m.getQuantityInStock());
            ps.setInt(6, m.getReorderLevel());
            ps.setDate(7, m.getExpiryDate());
            ps.setInt(8, m.getSupplierId());
            ps.setInt(9, m.getMedicineId());

            // returns true if the update was successful
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            // print an error message and return false if the update failed
            System.out.println("Update medicine error: " + e.getMessage());
            return false;
        }

    }

    // permanently removes a medicine record from the database using its id
    public boolean deleteMedicine(int id){

        // sql query to remove a row from the medicines table matching the given ID
        String sql = "DELETE FROM medicines " + "WHERE medicine_id = ?";

        // connect to the database and run the delete query
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            // returns true if the record was successfully deleted
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            // print an error message and return false if deletion fails
            System.out.println("Delete medicine error: " + e.getMessage());
            return false;

        }

    }

    // helper function that reads data fields from a raw database row and builds a medicine object
    private Medicine readMedicine(ResultSet rs)
            throws SQLException {

        // returns each field (id, name, company, price, stock, etc.) to recreate the medicine object
        return new Medicine(
                rs.getInt("medicine_id"),
                rs.getString("name"),
                rs.getString("company"),
                rs.getString("medicine_type"),
                rs.getDouble("price"),
                rs.getInt("quantity_in_stock"),
                rs.getInt("reorder_level"),
                rs.getDate("expiry_date"),
                rs.getInt("supplier_id")
        );
    }

}