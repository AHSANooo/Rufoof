package ui.auth;

import javax.swing.*;
import java.awt.*;
import ui.common.Theme;
import ui.common.StyledButton;
import ui.common.UIUtils;

public class RegisterScreen extends JFrame {

    public RegisterScreen() {
        setTitle("Rufoof - Register");
        setSize(400, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Theme.BG_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Logo/Title
        JLabel titleLabel = new JLabel("Rufoof");
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Create Account");
        subtitleLabel.setFont(Theme.HEADER_FONT);
        subtitleLabel.setForeground(Theme.TEXT_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form
        JPanel formPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        formPanel.setBackground(Theme.BG_COLOR);
        formPanel.setMaximumSize(new Dimension(300, 300));

        JTextField nameField = new JTextField();
        nameField.setBorder(BorderFactory.createTitledBorder(null, "Full Name", 0, 0, Theme.STANDARD_FONT, Theme.TEXT_COLOR));
        nameField.setFont(Theme.STANDARD_FONT);
        UIUtils.styleTextField(nameField);

        JTextField emailField = new JTextField();
        emailField.setBorder(BorderFactory.createTitledBorder(null, "Email", 0, 0, Theme.STANDARD_FONT, Theme.TEXT_COLOR));
        emailField.setFont(Theme.STANDARD_FONT);
        UIUtils.styleTextField(emailField);
        
        JPasswordField passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createTitledBorder(null, "Password", 0, 0, Theme.STANDARD_FONT, Theme.TEXT_COLOR));
        passwordField.setFont(Theme.STANDARD_FONT);
        UIUtils.styleTextField(passwordField);

        StyledButton registerButton = new StyledButton("Register");

        // Actions
        registerButton.addActionListener(e -> handleRegister(nameField.getText(), emailField.getText(), new String(passwordField.getPassword())));

        formPanel.add(nameField);
        formPanel.add(emailField);
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(registerButton);

        // Footer Links
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(Theme.BG_COLOR);
        
        JLabel loginLink = new JLabel("<html><u>Back to Login</u></html>");
        loginLink.setForeground(Theme.PRIMARY_COLOR);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                openLogin();
            }
        });

        footerPanel.add(loginLink);

        // Add to main panel
        mainPanel.add(titleLabel);
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(footerPanel);

        add(mainPanel);
    }

    private void handleRegister(String name, String email, String password) {
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        models.MockData.addUser(email, password, name);
        JOptionPane.showMessageDialog(this, "Registration Successful! Please Login.");
        openLogin();
    }

    private void openLogin() {
        new LoginScreen().setVisible(true);
        this.dispose();
    }
}
