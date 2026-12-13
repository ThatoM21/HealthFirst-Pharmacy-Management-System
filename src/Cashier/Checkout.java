package Cashier;

import db.DatabaseConnection;
import model.User;
import model.Supplier;
import model.Medicine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;

// main class that handles the checkout process for a customer
public class Checkout {

    // stores information about the logged-in cashier and items currently in the shopping cart
    private User cashier;
    private DefaultTableModel cartModel;

    // sets up a new checkout session with the cashier's details
    public Checkout(User cashier, DefaultTableModel cartModel) {
        this.cashier = cashier;
        this.cartModel = cartModel;
    }

    // handles the full checkout process from confirmation to saving the sale
    public boolean processSale() {

        // calculate the grand total price
        double total = calculateTotal();
        int choice = JOptionPane.showConfirmDialog(
                null,
                String.format("Complete sale for R%.2f?", total),
                "Confirm Sale",
                JOptionPane.YES_NO_OPTION
        );

        // stop the sale if the cashier clicks 'no' or closes the pop-up
        if (choice != JOptionPane.YES_OPTION) {
            return false;
        }

        Connection connection = null;

        try {
            // open a connection to the database
            connection = DatabaseConnection.getConnection();

            // turn off auto-save so we can cancel changes if something goes wrong later
            connection.setAutoCommit(false);

            // prepare the database command to create a main receipt record for this sale
            String saleSQL = "INSERT INTO sales(total_amount, user_id) VALUES(?, ?)";
            int saleId;

            PreparedStatement ps = connection.prepareStatement(saleSQL, Statement.RETURN_GENERATED_KEYS);
            ps.setDouble(1, total);
            ps.setInt(2, cashier.getUserId());
            ps.executeUpdate();

            // get the unique ID number generated for this new sale
            ResultSet keys = ps.getGeneratedKeys();

            if (!keys.next()) {
                throw new SQLException("Could not create sale.");
            }

            saleId = keys.getInt(1);
            keys.close();
            ps.close();

            // database queries to record each bought item and decrease medicine inventory
            String itemSQL = "INSERT INTO sales_items(sales_id, medicine_id, quantity_sold, price_at_sale) VALUES(?, ?, ?, ?)";
            String stockSQL = "UPDATE medicines SET quantity_in_stock = quantity_in_stock - ? WHERE medicine_id = ? AND quantity_in_stock >= ?";

            // create a list to store lines of text for printing the customer receipt
            ArrayList<String> billLines = new ArrayList<String>();

            PreparedStatement itemPS = connection.prepareStatement(itemSQL);
            PreparedStatement stockPS = connection.prepareStatement(stockSQL);

            // loop through every item sitting in the shopping cart one by one
            for (int i = 0; i < cartModel.getRowCount(); i++) {

                // item details
                int medicineId = Integer.parseInt(cartModel.getValueAt(i, 0).toString());
                String medicineName = cartModel.getValueAt(i, 1).toString();
                double price = Double.parseDouble(cartModel.getValueAt(i, 2).toString());
                int quantity = Integer.parseInt(cartModel.getValueAt(i, 3).toString());

                // update stock quantity in the database if there is enough stock available
                stockPS.setInt(1, quantity);
                stockPS.setInt(2, medicineId);
                stockPS.setInt(3, quantity);

                int updated = stockPS.executeUpdate();

                // stop the checkout if there isn't enough inventory
                if (updated == 0) {
                    throw new SQLException("Not enough stock for " + medicineName);
                }

                // link this individual item to the overall sale record in the database
                itemPS.setInt(1, saleId);
                itemPS.setInt(2, medicineId);
                itemPS.setInt(3, quantity);
                itemPS.setDouble(4, price);

                itemPS.executeUpdate();

                double subtotal = price * quantity;
                billLines.add(medicineName + " x" + quantity + " = R" + String.format("%.2f", subtotal));
            }

            itemPS.close();
            stockPS.close();

            // permanently save all database updates
            connection.commit();

            // display the finished receipt window on the screen
            BillGUI billGUI = new BillGUI(saleId, cashier, billLines, total);
            billGUI.setVisible(true);

            return true;

        } catch (SQLException e) {

            // undo all changes made during this checkout attempt if an error occurs
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException rollbackError) {
                rollbackError.printStackTrace();
            }

            // show an error pop-up
            JOptionPane.showMessageDialog(null, "Sale could not be completed.\n" + e.getMessage());
            return false;

        } finally {

            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // function to calculate the total cost of all items
    private double calculateTotal() {

        double total = 0;

        // loops through each row in the cart and add the row subtotal to the running total
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            total = total + Double.parseDouble(cartModel.getValueAt(i, 4).toString());
        }

        return total;
    }
}