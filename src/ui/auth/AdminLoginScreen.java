package ui.auth;

import javax.swing.*;
import java.awt.*;
import ui.common.Theme;
import ui.common.StyledButton;
import ui.common.UIUtils;

public class AdminLoginScreen extends JFrame {

    public AdminLoginScreen() {
        setTitle("Rufoof - Admin Login");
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

        JLabel subtitleLabel = new JLabel("Admin Login");
        subtitleLabel.setFont(Theme.HEADER_FONT);
        subtitleLabel.setForeground(Theme.ACCENT_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        formPanel.setBackground(Theme.BG_COLOR);
        formPanel.setMaximumSize(new Dimension(300, 200));

        JTextField emailField = new JTextField();
        emailField.setBorder(BorderFactory.createTitledBorder(null, "Email", 0, 0, Theme.STANDARD_FONT, Theme.TEXT_COLOR));
        emailField.setFont(Theme.STANDARD_FONT);
        UIUtils.styleTextField(emailField);
        
        JPasswordField passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createTitledBorder(null, "Password", 0, 0, Theme.STANDARD_FONT, Theme.TEXT_COLOR));
        passwordField.setFont(Theme.STANDARD_FONT);
        UIUtils.styleTextField(passwordField);

        StyledButton loginButton = new StyledButton("Login as Admin", Theme.ACCENT_COLOR);

        // Actions
        loginButton.addActionListener(e -> handleLogin(emailField.getText(), new String(passwordField.getPassword())));

        formPanel.add(emailField);
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(loginButton);

        // Footer Links
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(Theme.BG_COLOR);
        
        JLabel userLink = new JLabel("<html><u>User Login</u></html>");
        userLink.setForeground(Theme.PRIMARY_COLOR);
        userLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        userLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                openUserLogin();
            }
        });

        footerPanel.add(userLink);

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
        models.User user = models.MockData.login(email, password);
        if (user != null && user.getRole().equals("ADMIN")) {
            new ui.admin.AdminDashboard(user).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Admin credentials", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openUserLogin() {
        new LoginScreen().setVisible(true);
        this.dispose();
    }
}
