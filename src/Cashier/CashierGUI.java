// defines where this file lives in the project folder structure
package Cashier;

// imports extra tools and existing user info needed to run this screen
import model.User;
import auth.LoginGUI;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// sets up the main window for the cashier screen
public class CashierGUI extends JFrame {

    // stores the details of the person currently logged in
    private User loggedInUser;
    public CashierGUI(User user) {

        // saves the logged-in user's info inside this window class
        this.loggedInUser = user;

        // sets up the window title, screen size, close button action
        setTitle("HealthFirst PIMS - Cashier");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        POSPanel posPanel = new POSPanel(loggedInUser);

        add(posPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        JLabel welcomeLabel = new JLabel(
                "Cashier: " + loggedInUser.getFullName()
        );

        // logout button
        JButton logoutButton = new JButton("Logout");

        // tells the logout button to run the logout sequence when clicked
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });

        bottomPanel.add(welcomeLabel, BorderLayout.WEST);
        bottomPanel.add(logoutButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // makes the main window visible on the screen
        setVisible(true);
    }

    // handles logging out the user safely
    private void logout() {

        // shows a popup box asking the cashier to confirm if they want to log out
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );

        // if the cashier clicks 'yes', it closes this screen and reopens the login window
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginGUI();
        }
    }
}