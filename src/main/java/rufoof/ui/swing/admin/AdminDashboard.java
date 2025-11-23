package rufoof.ui.swing.admin;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import rufoof.ui.swing.common.Theme;
import javax.swing.*;
import rufoof.entities.User;

public class AdminDashboard extends JFrame {
    private User user;

    public AdminDashboard(User user) {
        this.user = user;
        setTitle("Rufoof - Admin Dashboard");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Content Panel (CardLayout)
        JPanel contentPanel = new JPanel(new CardLayout());
        contentPanel.setBackground(Theme.BG_COLOR);

        // Screens
        contentPanel.add(new rufoof.ui.swing.admin.AdminHomePanel(), "Home");
        contentPanel.add(new rufoof.ui.swing.admin.UserManagementScreen(), "Users");
        contentPanel.add(new rufoof.ui.swing.admin.SuggestionsScreen(), "Suggestions");

        // Sidebar
        rufoof.ui.swing.common.Sidebar sidebar = new rufoof.ui.swing.common.Sidebar("Admin Panel", this::logout);

        sidebar.addMenuButton("Dashboard", () -> showCard(contentPanel, "Home"));
        sidebar.addMenuButton("Manage Users", () -> showCard(contentPanel, "Users"));
        sidebar.addMenuButton("View Suggestions", () -> showCard(contentPanel, "Suggestions"));

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void showCard(JPanel panel, String name) {
        CardLayout cl = (CardLayout) panel.getLayout();
        cl.show(panel, name);
    }

    private void logout() {
        new rufoof.ui.swing.auth.LoginScreen().setVisible(true);
        this.dispose();
    }
}
