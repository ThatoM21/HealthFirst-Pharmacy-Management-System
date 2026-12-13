package Admin;


import model.User;
import auth.LoginGUI;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// creates the main admin screen window
public class AdminGUI extends JFrame {

    // stores details about the person currently logged in
    private User loggedInUser;

    // sets up and displays the screen when an admin logs in
    public AdminGUI(User user) {

        // remembers who logged in and displays the administrators name
        this.loggedInUser = user;

        // configure window settings like title, screen size, and starting position
        setTitle("HealthFirst PIMS - Administrator");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);


        JTabbedPane tabbedPane = new JTabbedPane();


        MedicinePanel medicinePanel = new MedicinePanel();
        tabbedPane.addTab("Manage Medicines", medicinePanel);


        SupplierPanel supplierPanel = new SupplierPanel();
        tabbedPane.addTab("Manage Suppliers", supplierPanel);


        AdminPanel adminPanel = new AdminPanel();
        tabbedPane.addTab("Users & Reports", adminPanel);


        add(tabbedPane, BorderLayout.CENTER);

        // create a bottom section to display user info and the logout button side-by-side
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // show a text message with the full name of the logged-in administrator
        JLabel welcomeLabel = new JLabel(
                "Logged in as Administrator: " + loggedInUser.getFullName()
        );

        // create the logout button
        JButton logoutButton = new JButton("Logout");

        // logout button what to do when someone clicks it
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });

        // arrange the welcome text on the left and logout button on the right
        bottomPanel.add(welcomeLabel, BorderLayout.WEST);
        bottomPanel.add(logoutButton, BorderLayout.EAST);

        // place the bottom bar at the bottom of the main window
        add(bottomPanel, BorderLayout.SOUTH);

        // makes the window visible on the screen
        setVisible(true);
    }

    // logging out the user
    private void logout() {

        // pop up a confirmation box asking the user if they really want to log out
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );

        // if the user clicks "yes", close this window and open the login screen again
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginGUI();
        }
    }
}