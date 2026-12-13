package Cashier;

import model.Medicine;
import dao.MedicineDataAccessObject;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class POSPanel extends JPanel {

    private MedicineDataAccessObject medicineDataAccessObject;
    private User cashier;

    private JTextField searchField;

    private JTable medicineTable;
    private DefaultTableModel medicineModel;

    private JTable cartTable;
    private DefaultTableModel cartModel;

    private JLabel totalLabel;

    public POSPanel(User cashier) {

        this.cashier = cashier;
        medicineDataAccessObject = new MedicineDataAccessObject();

        setLayout(new BorderLayout(10, 10));

        createSearchSection();
        createMedicineTable();
        createCartSection();

        loadMedicines("");
    }

    private void createSearchSection() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Search Medicine"));

        searchField = new JTextField();

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttons = new JPanel();
        buttons.add(searchButton);
        buttons.add(refreshButton);

        panel.add(searchField, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.EAST);

        add(panel, BorderLayout.NORTH);

        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchMedicines();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadMedicines("");
            }
        });

        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchMedicines();
            }
        });
    }

    // creates the table that will store the the medicine
    // and it pulls data fromm the database
    private void createMedicineTable() {

        String[] columns = {
                "ID", "Name", "Company", "Type", "Price", "Stock", "Expiry"
        };

        medicineModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        medicineTable = new JTable(medicineModel);

        JButton addButton = new JButton("Add Selected Medicine");

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addSelectedMedicine();
            }
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Available Medicines"));

        panel.add(new JScrollPane(medicineTable), BorderLayout.CENTER);
        panel.add(addButton, BorderLayout.SOUTH);

        add(panel, BorderLayout.CENTER);
    }

    // this will display the cart section, and display what the customer has chose to purchase
    private void createCartSection() {

        String[] columns = {
                "Medicine ID", "Medicine", "Price", "Quantity", "Subtotal"
        };

        cartModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(cartModel);

        totalLabel = new JLabel("Total: R0.00");

        JButton removeButton = new JButton("Remove Selected");
        JButton clearButton = new JButton("Clear Cart");
        JButton checkoutButton = new JButton("Checkout");

        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeFromCart();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearCart();
            }
        });

        checkoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                checkout();
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(removeButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(checkoutButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));

        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        cartPanel.add(bottomPanel, BorderLayout.SOUTH);

        cartPanel.setPreferredSize(new Dimension(1000, 220));

        add(cartPanel, BorderLayout.SOUTH);
    }
    // shows the selected medicine the customer purchases
    private void loadMedicines(String search) {

        medicineModel.setRowCount(0);

        ArrayList<Medicine> medicines;

        if (search.isEmpty()) {
            medicines = medicineDataAccessObject.getAllMedicine();
        } else {
            medicines = medicineDataAccessObject.searchMedicine(search);
        }

        for (int i = 0; i < medicines.size(); i++) {
            Medicine medicine = medicines.get(i);
            medicineModel.addRow(new Object[]{
                    medicine.getMedicineId(),
                    medicine.getName(),
                    medicine.getCompany(),
                    medicine.getMedicineType(),
                    medicine.getPrice(),
                    medicine.getQuantityInStock(),
                    medicine.getExpiryDate()
            });
        }
    }
    // searches the medicine, and checks if its in the database
    private void searchMedicines() {
        String search = searchField.getText().trim();
        loadMedicines(search);
    }

    // function to add the chosen medicine to the stck
    private void addSelectedMedicine() {

        int row = medicineTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine.");
            return;
        }

        int medicineId = Integer.parseInt(medicineModel.getValueAt(row, 0).toString());
        String name = medicineModel.getValueAt(row, 1).toString();
        double price = Double.parseDouble(medicineModel.getValueAt(row, 4).toString());
        int stock = Integer.parseInt(medicineModel.getValueAt(row, 5).toString());

        if (stock <= 0) {
            JOptionPane.showMessageDialog(this, "This medicine is out of stock.");
            return;
        }

        String quantityInput = JOptionPane.showInputDialog(this, "Enter quantity:");

        if (quantityInput == null) {
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityInput);

            if (quantity <= 0 || quantity > stock) {
                JOptionPane.showMessageDialog(this, "Invalid quantity.");
                return;
            }

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                int existingId = Integer.parseInt(cartModel.getValueAt(i, 0).toString());

                if (existingId == medicineId) {
                    int existingQuantity = Integer.parseInt(cartModel.getValueAt(i, 3).toString());
                    int newQuantity = existingQuantity + quantity;

                    if (newQuantity > stock) {
                        JOptionPane.showMessageDialog(this, "Not enough stock available.");
                        return;
                    }

                    double subtotal = price * newQuantity;
                    cartModel.setValueAt(newQuantity, i, 3);
                    cartModel.setValueAt(subtotal, i, 4);

                    updateTotal();
                    return;
                }
            }

            double subtotal = price * quantity;
            cartModel.addRow(new Object[]{medicineId, name, price, quantity, subtotal});

            updateTotal();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid quantity.");
        }
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item in the cart.");
            return;
        }
        cartModel.removeRow(row);
        updateTotal();
    }

    private void clearCart() {
        cartModel.setRowCount(0);
        updateTotal();
    }

    private double calculateTotal() {
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            total = total + Double.parseDouble(cartModel.getValueAt(i, 4).toString());
        }
        return total;
    }

    private void updateTotal() {
        double total = calculateTotal();
        totalLabel.setText(String.format("Total: R%.2f", total));
    }

    private void checkout() {

        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "The cart is empty.");
            return;
        }

        Checkout checkout = new Checkout(cashier, cartModel);

        boolean successful = checkout.processSale();

        if (successful) {
            clearCart();
            loadMedicines(searchField.getText().trim());
        }
    }
}