package auth;
import Admin.AdminGUI;
import Cashier.CashierGUI;
import dao.UserDataAccessObject;
import model.User;

import javax.swing.*;
import java.awt.*;

public class LoginGUI extends JFrame{

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginGUI(){

        setTitle("HealthFirst PIMS - Login");
        setSize(420, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        /*
        Create login panel
        */
        JPanel panel = new JPanel(new GridLayout (5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        /*
        Username
        */
        panel.add(new JLabel("Username: "));
        usernameField = new JTextField();
        panel.add(usernameField);

        /*
        Password
        */
        panel.add(new JLabel("Password: "));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        /*
        Login button
        */
        panel.add(new JLabel(""));
        JButton loginButton = new JButton("LOGIN");
        panel.add(loginButton);

        /*
        Clear field button
        */
        panel.add(new JLabel(""));
        JButton clearButton = new JButton("CLEAR");
        panel.add(clearButton);
        add(panel);

        /*
        Button actions
        */
        // loginButton.addActionListener(e -> login());
        loginButton.addActionListener(e -> {
            System.out.println("LOGIN BUTTON WAS CLICKED");
            login();
        });

        clearButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
        });
        setVisible(true);

    }

    /*
    Check user login details
    */
    private void login() {

        System.out.println("LOGIN METHOD WAS CALLED");

        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        System.out.println("Username entered: " + username);

        UserDataAccessObject userDAO = new UserDataAccessObject();
        User user = userDAO.login(username, password);

        System.out.println("User returned: " + user);

        if (user != null) {

            dispose();

            if (user.getRole().equalsIgnoreCase("Admin")) {
                new AdminGUI(user);
            }
            else if (user.getRole().equalsIgnoreCase("Cashier")) {
                new CashierGUI(user);
            }
            else {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid user role."
                );
            }

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password."
            );
        }
    }


}
