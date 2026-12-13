package Admin;

import model.User;
import dao.UserDataAccessObject;
import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;

// main class that creates the administrator screen layout
public class AdminPanel extends JPanel {

    // helper object for talking to the user section of the database
    private UserDataAccessObject userDataAccessObject;

    // elements for displaying and tracking the cashier table on screen
    private JTable userTable;
    private DefaultTableModel userTableModel;

    // input boxes where the admin types in new cashier details
    private JTextField usernameField;
    private JTextField passwordField;
    private JTextField fullNameField;

    // keeps track of which cashier row the admin currently clicked on
    private int selectedUserId = -1;

    // elements for displaying the reports table on screen
    private JTable reportTable;
    private DefaultTableModel reportModel;

    // constructor that runs when the admin panel is first created
    public AdminPanel() {

        // sets up the database helper object
        userDataAccessObject = new UserDataAccessObject();

        // sets the main layout style for the window
        setLayout(new BorderLayout());

        // creates a tabbed container so the admin can switch between different views
        JTabbedPane tabs = new JTabbedPane();

        // adds two main tabs to the window: cashier management and reports
        tabs.addTab("Cashier Management", createUserPanel());
        tabs.addTab("Reports", createReportsPanel());

        // places the tabs in the center of the screen
        add(tabs, BorderLayout.CENTER);
    }

    // creates the entire visual layout for managing cashiers (form, table, buttons)
    private JPanel createUserPanel() {

        // main background container for this tab
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // form layout grid for adding a new cashier
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));

        // gives the form section a visible titled border
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Create Cashier")
        );

        // adds label and text field for username input
        formPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        // adds label and text field for password input
        formPanel.add(new JLabel("Password:"));
        passwordField = new JTextField();
        formPanel.add(passwordField);

        // adds label and text field for full name input
        formPanel.add(new JLabel("Full Name:"));
        fullNameField = new JTextField();
        formPanel.add(fullNameField);

        // creates the button to submit the new cashier form
        JButton addButton = new JButton("Create Cashier");

        // adds a blank spacer and the submit button to align properly in the grid
        formPanel.add(new JLabel(""));
        formPanel.add(addButton);

        // puts the input form at the top of the tab
        panel.add(formPanel, BorderLayout.NORTH);

        // sets up the table columns for displaying existing cashiers
        String[] columns = {"ID", "Username", "Full Name", "Role"};

        // configures table rules so users cannot edit cell values directly on screen
        userTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // builds the visual table component using the column model
        userTable = new JTable(userTableModel);

        // detects when an admin clicks on a specific cashier row in the table
        userTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int row = userTable.getSelectedRow();
                    if (row != -1) {
                        // stores the unique ID number of the selected cashier
                        selectedUserId = Integer.parseInt(
                                userTableModel.getValueAt(row, 0).toString()
                        );
                    }
                }
            }
        });

        // wraps the table in a scrollable pane and places it in the center
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        // creates a bottom bar to hold action buttons
        JPanel buttonPanel = new JPanel();

        JButton deleteButton = new JButton("Delete Selected Cashier");
        JButton refreshButton = new JButton("Refresh");

        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        // puts the button bar at the bottom of the tab
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // connects the "Create Cashier" button click to its corresponding logic
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createCashier();
            }
        });

        // connects the Delete button click to its logic
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteCashier();
            }
        });

        // connects the "Refresh" button click to reload the list from the database
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCashiers();
            }
        });

        // loads all current cashiers from the database when the panel first loads
        loadCashiers();

        return panel;
    }

    // fetches all cashiers from the database and fills the screen table
    private void loadCashiers() {

        // clears all existing rows out of the table first
        userTableModel.setRowCount(0);

        // asks the database helper for a fresh list of cashiers
        ArrayList<User> cashiers = userDataAccessObject.getCashiers();

        // loops through each cashier retrieved and adds them as a new row in the table
        for (int i = 0; i < cashiers.size(); i++) {
            User cashier = cashiers.get(i);
            userTableModel.addRow(new Object[]{
                    cashier.getUserId(),
                    cashier.getUsername(),
                    cashier.getFullName(),
                    cashier.getRole()
            });
        }
    }

    // handles adding a new cashier when the admin submits the form
    private void createCashier() {

        // grabs whatever text was typed into the input boxes, trimming extra spaces
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String fullName = fullNameField.getText().trim();

        // checks if any input box was left empty
        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all fields.");
            return;
        }

        // attempts to save the new user into the database as a "Cashier"
        boolean success = userDataAccessObject.addUser(username, password, "Cashier", fullName);

        // gives feedback to the user depending on whether saving worked or failed
        if (success) {
            JOptionPane.showMessageDialog(this, "Cashier created successfully.");
            // clears out the input fields for the next entry
            usernameField.setText("");
            passwordField.setText("");
            fullNameField.setText("");
            // reloads the table to show the new cashier
            loadCashiers();
        } else {
            JOptionPane.showMessageDialog(this, "Could not create cashier. Check if the username already exists.");
        }
    }

    // handles deleting a cashier selected from the table
    private void deleteCashier() {

        // ensures the admin actually selected someone from the list first
        if (selectedUserId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a cashier.");
            return;
        }

        // shows a confirmation popup asking "Are you sure?"
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete this cashier?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        // if the admin clicks "Yes", deletes the row from the database
        if (choice == JOptionPane.YES_OPTION) {
            if (userDataAccessObject.deleteUser(selectedUserId)) {
                JOptionPane.showMessageDialog(this, "Cashier deleted.");
                selectedUserId = -1; // resets the selection indicator
                loadCashiers(); // reloads the table to remove the deleted cashier
            } else {
                JOptionPane.showMessageDialog(this, "Could not delete cashier.");
            }
        }
    }

    // creates the visual layout for the reports section
    private JPanel createReportsPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        // creates top panel containing all the report choice buttons
        JPanel buttonPanel = new JPanel();

        JButton salesButton = new JButton("Sales Report");
        JButton itemButton = new JButton("Item-Wise Report");
        JButton lowStockButton = new JButton("Low Stock Report");
        JButton expiryButton = new JButton("Expiry Report");

        buttonPanel.add(salesButton);
        buttonPanel.add(itemButton);
        buttonPanel.add(lowStockButton);
        buttonPanel.add(expiryButton);

        panel.add(buttonPanel, BorderLayout.NORTH);

        // creates empty table view ready to display report data
        reportModel = new DefaultTableModel();
        reportTable = new JTable(reportModel);

        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        // attaches click actions to each report button
        salesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadSalesReport();
            }
        });

        itemButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadItemReport();
            }
        });

        lowStockButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadLowStockReport();
            }
        });

        expiryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadExpiryReport();
            }
        });

        return panel;
    }

    // queries the database for total sales activity and displays it in the table
    private void loadSalesReport() {

        // defines table columns for sales
        String[] columns = {"Sale ID", "Sale Date", "Cashier", "Total"};

        reportModel.setColumnIdentifiers(columns);
        reportModel.setRowCount(0);

        // database query to fetch sales merged with who made the sale, newest first
        String sql = "SELECT s.sales_id, s.sales_date, u.full_name, s.total_amount " +
                "FROM sales s JOIN users u ON s.user_id = u.user_id " +
                "ORDER BY s.sales_date DESC";

        // connects to database, runs query, and populates table rows
        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                reportModel.addRow(new Object[]{
                        rs.getInt("sales_id"),
                        rs.getTimestamp("sales_date"),
                        rs.getString("full_name"),
                        rs.getDouble("total_amount")
                });
            }


            rs.close();
            ps.close();
            con.close();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // queries database for item sales summaries (which medicines sold most)
    private void loadItemReport() {

        // defines table columns for product breakdown
        String[] columns = {"Medicine", "Quantity Sold", "Revenue"};

        reportModel.setColumnIdentifiers(columns);
        reportModel.setRowCount(0);

        // database query to add up total quantities and revenue per medicine
        String sql = "SELECT m.name, SUM(si.quantity_sold) AS total_quantity, " +
                "SUM(si.quantity_sold * si.price_at_sale) AS revenue " +
                "FROM sales_items si JOIN medicines m ON si.medicine_id = m.medicine_id " +
                "GROUP BY m.medicine_id, m.name ORDER BY total_quantity DESC";

        // connects to database, runs query, and populates table rows
        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                reportModel.addRow(new Object[]{
                        rs.getString("name"),
                        rs.getInt("total_quantity"),
                        rs.getDouble("revenue")
                });
            }


            rs.close();
            ps.close();
            con.close();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // queries the database for medicines running low on stock
    private void loadLowStockReport() {

        // defines table columns for low stock warning
        String[] columns = {"ID", "Medicine", "Quantity", "Reorder Level"};

        reportModel.setColumnIdentifiers(columns);
        reportModel.setRowCount(0);

        // query to find items where current stock is less than or equal to minimum threshold
        String sql = "SELECT medicine_id, name, quantity_in_stock, reorder_level " +
                "FROM medicines WHERE quantity_in_stock <= reorder_level " +
                "ORDER BY quantity_in_stock ASC";

        // connects to database, and runs the query
        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                reportModel.addRow(new Object[]{
                        rs.getInt("medicine_id"),
                        rs.getString("name"),
                        rs.getInt("quantity_in_stock"),
                        rs.getInt("reorder_level")
                });
            }


            rs.close();
            ps.close();
            con.close();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // queries the database for medicines expiring within the next 30 days
    private void loadExpiryReport() {

        // defines table columns for upcoming expirations
        String[] columns = {"ID", "Medicine", "Expiry Date", "Quantity"};

        reportModel.setColumnIdentifiers(columns);
        reportModel.setRowCount(0);

        // query to find items expiring between today and 1 month from now
        String sql = "SELECT medicine_id, name, expiry_date, quantity_in_stock " +
                "FROM medicines WHERE expiry_date BETWEEN CURDATE() " +
                "AND DATE_ADD(CURDATE(), INTERVAL 1 MONTH) ORDER BY expiry_date ASC";

        // connects to database, runs query, and populates table rows
        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                reportModel.addRow(new Object[]{
                        rs.getInt("medicine_id"),
                        rs.getString("name"),
                        rs.getDate("expiry_date"),
                        rs.getInt("quantity_in_stock")
                });
            }

            // closes database connections
            rs.close();
            ps.close();
            con.close();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // warning box shows when there's a database error message if something fails
    private void showDatabaseError(SQLException e) {
        JOptionPane.showMessageDialog(this, "Database error:\n" + e.getMessage());
    }
}