package Admin;
import model.Supplier;
import dao.SupplierDataAccessObject;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;


public class SupplierPanel extends JPanel {

    // helper tool to talk to the database
    private SupplierDataAccessObject supplierDataAccessObject;

    // elements for building the table that displays supplier details
    private JTable supplierTable;
    private DefaultTableModel tableModel;

    // text entry boxes where users type supplier details
    private JTextField nameField;
    private JTextField contactField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextArea addressArea;

    // keeps track of which supplier is currently clicked on
    private int selectedSupplierId = -1;

    // the constructor sets up the screen layout, creates form/table, and fetches initial data
    public SupplierPanel() {

        // initialize the database connection helper
        supplierDataAccessObject = new SupplierDataAccessObject();

        setLayout(new BorderLayout(10, 10));

        createForm();
        createTable();

        // pull saved supplier details from the database
        loadSuppliers();
    }


    private void createForm() {


        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Supplier Information")
        );

        // labels and input boxes for typing supplier details
        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Contact Person:"));
        contactField = new JTextField();
        formPanel.add(contactField);

        formPanel.add(new JLabel("Phone:"));
        phoneField = new JTextField();
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        // address input area with scroll support for longer text
        formPanel.add(new JLabel("Address:"));
        addressArea = new JTextArea(3, 20);
        formPanel.add(new JScrollPane(addressArea));

        // attach input section to top part of the main screen
        add(formPanel, BorderLayout.NORTH);

        // section holding action buttons at bottom of the form
        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // attach button panel to bottom of main screen
        add(buttonPanel, BorderLayout.SOUTH);

        // listen for button clicks
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addSupplier();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSupplier();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSupplier();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
    }

    // builds table view displaying all saved suppliers
    private void createTable() {

        // column labels shown at top of table
        String[] columns = {
                "ID", "Name", "Contact Person", "Phone", "Email", "Address"
        };

        // table setup ensuring users cannot edit cells directly by typing in table rows
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        supplierTable = new JTable(tableModel);
        supplierTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // detects when user selects a row in table and loads its details into input form
        supplierTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    selectSupplier();
                }
            }
        });

        add(new JScrollPane(supplierTable), BorderLayout.CENTER);
    }

    // fetches supplier list from database
    private void loadSuppliers() {

        // clear existing rows from table view
        tableModel.setRowCount(0);

        // fetch fresh supplier list from database
        ArrayList<Supplier> suppliers = supplierDataAccessObject.getAllSuppliers();

        // loop through list and insert each supplier into a table
        for (int i = 0; i < suppliers.size(); i++) {
            Supplier supplier = suppliers.get(i);
            tableModel.addRow(new Object[]{
                    supplier.getSupplierId(),
                    supplier.getName(),
                    supplier.getContactPerson(),
                    supplier.getPhone(),
                    supplier.getEmail(),
                    supplier.getAddress()
            });
        }
    }

    // populates text fields using data from rows in the table
    private void selectSupplier() {

        int row = supplierTable.getSelectedRow();

        // do nothing if no row is selected
        if (row == -1) {
            return;
        }

        // extract values from chosen table row and copy them into text boxes
        selectedSupplierId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        contactField.setText(tableModel.getValueAt(row, 2).toString());
        phoneField.setText(tableModel.getValueAt(row, 3).toString());
        emailField.setText(tableModel.getValueAt(row, 4).toString());
        addressArea.setText(tableModel.getValueAt(row, 5).toString());
    }

    // gathers user input from text boxes and packages it into supplier object
    private Supplier getSupplierFromForm() {

        String name = nameField.getText().trim();

        // check that name field is filled out before proceeding
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Supplier name is required.");
            return null;
        }
        return new Supplier(
                selectedSupplierId,
                name,
                contactField.getText().trim(),
                phoneField.getText().trim(),
                emailField.getText().trim(),
                addressArea.getText().trim()
        );
    }

    // handles adding new supplier into database and refreshing interface
    private void addSupplier() {

        Supplier supplier = getSupplierFromForm();

        // stop if form input is invalid
        if (supplier == null) {
            return;
        }

        // save to database, show feedback message, clear input form, and refresh table
        if (supplierDataAccessObject.addSupplier(supplier)) {
            JOptionPane.showMessageDialog(this, "Supplier added successfully.");
            clearForm();
            loadSuppliers();
        } else {
            JOptionPane.showMessageDialog(this, "Could not add supplier.");
        }
    }

    // updates records for selected supplier in database
    private void updateSupplier() {

        // make sure user highlighted row before clicking update
        if (selectedSupplierId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier first.");
            return;
        }

        Supplier supplier = getSupplierFromForm();

        if (supplier == null) {
            return;
        }

        // apply changes to database, give user feedback, and refresh view
        if (supplierDataAccessObject.updateSupplier(supplier)) {
            JOptionPane.showMessageDialog(this, "Supplier updated successfully.");
            clearForm();
            loadSuppliers();
        } else {
            JOptionPane.showMessageDialog(this, "Could not update supplier.");
        }
    }

    // deletes currently selected supplier from the database
    private void deleteSupplier() {


        if (selectedSupplierId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier first.");
            return;
        }
        // ask user to confirm deletion before removing data
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete this supplier?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        // deletes a record from database if user answers yes
        if (choice == JOptionPane.YES_OPTION) {
            if (supplierDataAccessObject.deleteSupplier(selectedSupplierId)) {
                JOptionPane.showMessageDialog(this, "Supplier deleted successfully.");
                clearForm();
                loadSuppliers();
            } else {
                JOptionPane.showMessageDialog(this, "Could not delete supplier.");
            }
        }
    }
    // clears all input text fields and resets active table selection
    private void clearForm() {

        selectedSupplierId = -1;

        nameField.setText("");
        contactField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressArea.setText("");

        supplierTable.clearSelection();
    }
}