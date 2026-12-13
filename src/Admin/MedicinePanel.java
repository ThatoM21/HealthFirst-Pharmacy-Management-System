package Admin;

import model.Medicine;
import dao.MedicineDataAccessObject;
import model.Supplier;
import dao.SupplierDataAccessObject;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.util.ArrayList;

// defines the main screen panel for managing medicines
public class MedicinePanel extends JPanel {

    // helper objects that connect to the database for medicine and supplier records
    private MedicineDataAccessObject medicineDataAccessObject;
    private SupplierDataAccessObject supplierDataAccessObject;

    // elements to display medicine records in a grid table format
    private JTable medicineTable;
    private DefaultTableModel tableModel;

    // text input boxes for the user to type in medicine information
    private JTextField nameField;
    private JTextField companyField;
    private JTextField typeField;
    private JTextField priceField;
    private JTextField quantityField;
    private JTextField reorderField;
    private JTextField expiryField;

    private JComboBox<SupplierItem> supplierComboBox;

    // keeps track of which medicine is currently selected in the table, -1 means none selected
    private int selectedMedicineId = -1;
    public MedicinePanel() {

        medicineDataAccessObject = new MedicineDataAccessObject();
        supplierDataAccessObject = new SupplierDataAccessObject();

        // page layout spacing
        setLayout(new BorderLayout(10, 10));

        // build the visual form inputs and the data table
        createForm();
        createTable();

        // pull saved data from database
        loadMedicines();
        loadSuppliers();
    }

    // builds the input text boxes and button controls on screen
    private void createForm() {


        JPanel formPanel = new JPanel(new GridLayout(4, 4, 8, 8));
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Medicine Information")
        );

        // add labels and text fields for entering details
        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Company:"));
        companyField = new JTextField();
        formPanel.add(companyField);

        formPanel.add(new JLabel("Medicine Type:"));
        typeField = new JTextField();
        formPanel.add(typeField);

        formPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        formPanel.add(priceField);

        formPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        formPanel.add(quantityField);

        formPanel.add(new JLabel("Reorder Level:"));
        reorderField = new JTextField();
        formPanel.add(reorderField);

        formPanel.add(new JLabel("Expiry Date:"));
        expiryField = new JTextField();
        expiryField.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(expiryField);

        // dropdown menu for selecting a supplier
        formPanel.add(new JLabel("Supplier:"));
        supplierComboBox = new JComboBox<SupplierItem>();
        formPanel.add(supplierComboBox);

        // place input form at the top section
        add(formPanel, BorderLayout.NORTH);

        // create a row of interactive action buttons
        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        // place action buttons at the bottom section of the screen
        add(buttonPanel, BorderLayout.SOUTH);

        // button functions
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addMedicine();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateMedicine();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteMedicine();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadMedicines();
            }
        });
    }

    // builds the data table display area
    private void createTable() {

        String[] columns = {
                "ID", "Name", "Company", "Type",
                "Price", "Quantity", "Reorder", "Expiry", "Supplier ID"
        };
        // configure table to prevent editing directly inside table cells
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // set up table view and allow selecting only one row at a time
        medicineTable = new JTable(tableModel);
        medicineTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // trigger form autofill whenever user clicks on a table row
        medicineTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    selectMedicine();
                }
            }
        });

        // makes table scrollable and places it in the center
        add(new JScrollPane(medicineTable), BorderLayout.CENTER);
    }

    // fetches all medicine records from database
    private void loadMedicines() {
        tableModel.setRowCount(0);
        ArrayList<Medicine> medicines = medicineDataAccessObject.getAllMedicine();
        for (int i = 0; i < medicines.size(); i++) {
            Medicine medicine = medicines.get(i);
            tableModel.addRow(new Object[]{
                    medicine.getMedicineId(),
                    medicine.getName(),
                    medicine.getCompany(),
                    medicine.getMedicineType(),
                    medicine.getPrice(),
                    medicine.getQuantityInStock(),
                    medicine.getReorderLevel(),
                    medicine.getExpiryDate(),
                    medicine.getSupplierId()
            });
        }
    }

    // fetches supplier names from database
    private void loadSuppliers() {
        supplierComboBox.removeAllItems();
        ArrayList<Supplier> suppliers = supplierDataAccessObject.getAllSuppliers();
        for (int i = 0; i < suppliers.size(); i++) {
            Supplier supplier = suppliers.get(i);
            supplierComboBox.addItem(
                    new SupplierItem(supplier.getSupplierId(), supplier.getName())
            );
        }
    }

    // copies information from the table row into the form text boxes for editing
    private void selectMedicine() {
        int row = medicineTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        selectedMedicineId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        companyField.setText(tableModel.getValueAt(row, 2).toString());
        typeField.setText(tableModel.getValueAt(row, 3).toString());
        priceField.setText(tableModel.getValueAt(row, 4).toString());
        quantityField.setText(tableModel.getValueAt(row, 5).toString());
        reorderField.setText(tableModel.getValueAt(row, 6).toString());
        expiryField.setText(tableModel.getValueAt(row, 7).toString());

        // auto choose a supplier in dropdown menu
        int supplierId = Integer.parseInt(tableModel.getValueAt(row, 8).toString());
        for (int i = 0; i < supplierComboBox.getItemCount(); i++) {
            SupplierItem item = supplierComboBox.getItemAt(i);
            if (item.getId() == supplierId) {
                supplierComboBox.setSelectedIndex(i);
                break;
            }
        }
    }

    // reads text from input boxes and checks for missing data
    private Medicine getMedicineFromForm() {
        String name = nameField.getText().trim();
        String company = companyField.getText().trim();
        String type = typeField.getText().trim();

        // show warning popup if required text fields are left blank
        if (name.isEmpty() || company.isEmpty() || type.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete the medicine information.");
            return null;
        }

        // convert typed input text into proper numbers and dates
        try {
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());
            int reorder = Integer.parseInt(reorderField.getText());
            Date expiryDate = Date.valueOf(expiryField.getText());
            SupplierItem supplier = (SupplierItem) supplierComboBox.getSelectedItem();

            if (supplier == null) {
                JOptionPane.showMessageDialog(this, "Please select a supplier.");
                return null;
            }

            return new Medicine(selectedMedicineId, name, company, type, price, quantity, reorder, expiryDate, supplier.getId());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please check the price, quantity, reorder level and date.\nExpiry date must be YYYY-MM-DD.");
            return null;
        }
    }

    // saves a new medicine record into the database
    private void addMedicine() {
        Medicine medicine = getMedicineFromForm();
        if (medicine != null) {
            if (medicineDataAccessObject.addMedicine(medicine)) {
                JOptionPane.showMessageDialog(this, "Medicine added successfully.");
                clearForm();
                loadMedicines();
            } else {
                JOptionPane.showMessageDialog(this, "Could not add medicine.");
            }
        }
    }

    // updates an existing medicine record in the database
    private void updateMedicine() {
        if (selectedMedicineId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine first.");
            return;
        }
        Medicine medicine = getMedicineFromForm();
        if (medicine != null) {
            if (medicineDataAccessObject.updateMedicine(medicine)) {
                JOptionPane.showMessageDialog(this, "Medicine updated successfully.");
                clearForm();
                loadMedicines();
            } else {
                JOptionPane.showMessageDialog(this, "Could not update medicine.");
            }
        }
    }

    // removes selected medicine from database
    private void deleteMedicine() {
        if (selectedMedicineId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete this medicine?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            if (medicineDataAccessObject.deleteMedicine(selectedMedicineId)) {
                JOptionPane.showMessageDialog(this, "Medicine deleted successfully.");
                clearForm();
                loadMedicines();
            } else {
                JOptionPane.showMessageDialog(this, "Could not delete medicine.");
            }
        }
    }

    // empties all text boxes and resets the form
    private void clearForm() {
        selectedMedicineId = -1;
        nameField.setText("");
        companyField.setText("");
        typeField.setText("");
        priceField.setText("");
        quantityField.setText("");
        reorderField.setText("");
        expiryField.setText("");
        if (supplierComboBox.getItemCount() > 0) {
            supplierComboBox.setSelectedIndex(0);
        }
        medicineTable.clearSelection();
    }

    // helper class to store supplier id and name
    private static class SupplierItem {
        private int id;
        private String name;

        public SupplierItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}