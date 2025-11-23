package rufoof.ui.swing.auth;

import javax.swing.*;
import java.awt.*;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.StyledButton;
import rufoof.ui.swing.common.UIUtils;
import rufoof.ui.swing.common.HintTextField;
import rufoof.ui.swing.common.HintPasswordField;

import javax.swing.*;

import java.util.Optional;


import rufoof.config.SpringContext;
import rufoof.entities.User;
import rufoof.services.UserService;
import rufoof.ui.swing.admin.AdminDashboard;
import rufoof.ui.swing.user.general.UserDashboard;


public class LoginScreen extends JFrame {

    private final UserService userService;

    public LoginScreen() {
        // obtain UserService from Spring context
        this.userService = SpringContext.getBean(UserService.class);

        setTitle("Rufoof - Login");
        setSize(400, 500);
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

        JLabel subtitleLabel = new JLabel("Library System");
        subtitleLabel.setFont(Theme.HEADER_FONT);
        subtitleLabel.setForeground(Theme.TEXT_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        formPanel.setBackground(Theme.BG_COLOR);
        formPanel.setMaximumSize(new Dimension(300, 200));

        HintTextField emailField = new HintTextField("Email");
        emailField.setFont(Theme.STANDARD_FONT);

        HintPasswordField passwordField = new HintPasswordField("Password");
        passwordField.setFont(Theme.STANDARD_FONT);

        StyledButton loginButton = new StyledButton("Login");

        // Actions
        loginButton.addActionListener(e -> handleLogin(emailField.getText(), new String(passwordField.getPassword())));

        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(25));
        formPanel.add(loginButton);

        // Footer Links
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(Theme.BG_COLOR);

        JLabel adminLink = new JLabel("<html><u>Admin Login</u></html>");
        adminLink.setForeground(Theme.PRIMARY_COLOR);
        adminLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        adminLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                openAdminLogin();
            }
        });

        JLabel registerLink = new JLabel("<html><u>Register</u></html>");
        registerLink.setForeground(Theme.PRIMARY_COLOR);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                openRegister();
            }
        });

        footerPanel.add(adminLink);
        footerPanel.add(new JLabel(" | "));
        footerPanel.add(registerLink);

        // Add to main panel
        mainPanel.add(titleLabel);
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(footerPanel);

        add(mainPanel);
    }

    private void handleLogin(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter email and password", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Optional<User> optUser;
        try {
            optUser = userService.authenticate(email.trim(), password);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Authentication failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (optUser.isPresent()) {
            User user = optUser.get();
            // Route based on service-provided admin check
            SwingUtilities.invokeLater(() -> {
                if (userService.isAdmin(user)) {
                    new AdminDashboard(user).setVisible(true);
                } else {
                    new UserDashboard(user).setVisible(true);
                }
            });
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAdminLogin() {
        SwingUtilities.invokeLater(() -> {
            new AdminLoginScreen().setVisible(true);
            this.dispose();
        });
    }

    private void openRegister() {
        SwingUtilities.invokeLater(() -> {
            new RegisterScreen().setVisible(true);
            this.dispose();
        });
    }
}
