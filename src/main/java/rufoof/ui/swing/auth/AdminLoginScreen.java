package rufoof.ui.swing.auth;

import javax.swing.*;
import java.awt.*;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.StyledButton;
import rufoof.ui.swing.common.UIUtils;
import rufoof.ui.swing.common.HintTextField;
import rufoof.ui.swing.common.HintPasswordField;

import rufoof.config.SpringContext;
import rufoof.entities.User;
import rufoof.repositories.UserRepository;
import rufoof.ui.swing.admin.AdminDashboard;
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

        HintTextField emailField = new HintTextField("Email");
        emailField.setFont(Theme.STANDARD_FONT);

        HintPasswordField passwordField = new HintPasswordField("Password");
        passwordField.setFont(Theme.STANDARD_FONT);

        StyledButton loginButton = new StyledButton("Login as Admin", Theme.ACCENT_COLOR);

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

    // java
    private org.springframework.security.crypto.password.PasswordEncoder getPasswordEncoder() {
        try {
            return SpringContext.getBean(org.springframework.security.crypto.password.PasswordEncoder.class);
        } catch (Exception ex) {
            return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        }
    }

    private void handleLogin(String email, String password) {
        if (email == null || email.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please enter email", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        UserRepository userRepo = SpringContext.getBean(UserRepository.class);
        final org.springframework.security.crypto.password.PasswordEncoder encoder = getPasswordEncoder();

        userRepo.findByEmail(email).ifPresentOrElse(user -> {
            String storedHash = null;
            try { storedHash = (String) user.getClass().getMethod("getPasswordHash").invoke(user); }
            catch (Exception ignore) {}

            boolean passwordMatches = storedHash != null && encoder.matches(password, storedHash);
            if (passwordMatches && isAdmin(user)) {
                SwingUtilities.invokeLater(() -> {
                    new AdminDashboard(user).setVisible(true);
                    this.dispose();
                });
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin credentials", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }, () -> JOptionPane.showMessageDialog(this, "Invalid Admin credentials", "Error", JOptionPane.ERROR_MESSAGE));
    }

    private boolean isAdmin(User user) {
        if (user == null) return false;
        Object role = user.getRole();
        if (role == null) return false;
        if (role instanceof Enum) {
            return "ADMIN".equalsIgnoreCase(((Enum<?>) role).name());
        }
        return "ADMIN".equalsIgnoreCase(role.toString());
    }

    private void openUserLogin() {
        new LoginScreen().setVisible(true);
        this.dispose();
    }
}
