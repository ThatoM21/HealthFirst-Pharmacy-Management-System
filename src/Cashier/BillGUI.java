package Cashier;

import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

// defines a pop-up window named to display the receipt
public class BillGUI extends JDialog {

    private JTextArea billArea;

    public BillGUI(int saleId, User cashier, ArrayList<String> billLines, double total) {

        // set up the window size, title
        setTitle("HealthFirst Pharmacy - Bill");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setModal(true);

        // create the text area where the receipt text goes and prevent the user from editing it
        billArea = new JTextArea();
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        billArea.setEditable(false);

        // call the function below to sort the receipt details into text
        generateBill(saleId, cashier, billLines, total);

        // put the receipt text box in the middle of the screen with scroll bars if needed
        add(new JScrollPane(billArea), BorderLayout.CENTER);

        // create print and close buttons
        JPanel buttonPanel = new JPanel();

        JButton printButton = new JButton("Print");
        JButton closeButton = new JButton("Close");

        buttonPanel.add(printButton);
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // trigger the printing process when the print button is clicked
        printButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                printBill();
            }
        });

        // close the receipt pop-up window when the close button is clicked
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    // function to generate the receipt
    private void generateBill(int saleId, User cashier, ArrayList<String> billLines, double total) {

        // create a temporary text collector to assemble the receipt line by line
        StringBuilder bill = new StringBuilder();

        bill.append("====================================\n");
        bill.append("       HEALTHFIRST PHARMACY\n");
        bill.append("       SALES RECEIPT\n");
        bill.append("====================================\n");
        bill.append("Sale ID: ").append(saleId).append("\n");
        bill.append("Cashier: ").append(cashier.getFullName()).append("\n");
        bill.append("====================================\n");

        // loop through each item bought and add it to the receipt
        for (int i = 0; i < billLines.size(); i++) {
            bill.append(billLines.get(i)).append("\n");
        }

        bill.append("====================================\n");
        bill.append(String.format("TOTAL: R%.2f\n", total));
        bill.append("====================================\n");
        bill.append("Thank you for shopping with us!\n");

        // displays the receipt text inside the text area
        billArea.setText(bill.toString());
    }

    // function to print the receipt
    private void printBill() {

        try {
            // open standard system printer dialog and send text to printer
            boolean printed = billArea.print();

            if (printed) {
                JOptionPane.showMessageDialog(this, "Bill sent to printer.");
            }

            // error message shows if the printing process fails
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not print the bill.\n" + e.getMessage());
        }
    }
}