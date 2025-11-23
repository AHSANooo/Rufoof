package rufoof.ui.swing.auth;

import javax.swing.*;
import java.awt.*;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.StyledButton;
import rufoof.ui.swing.common.UIUtils;
import rufoof.ui.swing.common.HintTextField;
import rufoof.ui.swing.common.HintPasswordField;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

import rufoof.config.SpringContext;
import rufoof.entities.User;
import rufoof.services.UserService;


public class RegisterScreen extends JFrame {

    private final UserService userService;

    public RegisterScreen() {
        // obtain UserService from Spring context
        this.userService = SpringContext.getBean(UserService.class);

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

        HintTextField nameField = new HintTextField("Full Name");
        nameField.setFont(Theme.STANDARD_FONT);

        HintTextField emailField = new HintTextField("Email");
        emailField.setFont(Theme.STANDARD_FONT);

        HintPasswordField passwordField = new HintPasswordField("Password");
        passwordField.setFont(Theme.STANDARD_FONT);

        StyledButton registerButton = new StyledButton("Register");

        // Actions
        registerButton.addActionListener(e -> handleRegister(nameField.getText(), emailField.getText(), new String(passwordField.getPassword())));

        formPanel.add(nameField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(25));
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

    // java
    private void handleRegister(String name, String email, String password) {
        if (name == null || name.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User created = userService.register(name.trim(), email.trim(), password);
            if (created != null) {
                JOptionPane.showMessageDialog(this, "Registration Successful! Please Login.");
                SwingUtilities.invokeLater(this::openLogin);
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed: email may already be in use.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openLogin() {
        new LoginScreen().setVisible(true);
        this.dispose();
    }
}
