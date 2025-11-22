package ui.user.general;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import ui.common.Theme;
import models.User;

public class UserDashboard extends JFrame {
    private User user;

    public UserDashboard(User user) {
        this.user = user;
        setTitle("Rufoof - User Dashboard");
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
        contentPanel.add(new ui.user.borrower.BookSearchScreen(user), "Search");
        contentPanel.add(new ui.user.borrower.MyBorrowsScreen(user), "MyBorrows");
        contentPanel.add(new ui.user.lender.MyLibraryScreen(user), "MyLibrary");
        contentPanel.add(new ui.user.lender.IncomingRequestsScreen(user), "Requests");
        contentPanel.add(new ui.user.general.UserProfileScreen(user), "Profile");

        // Sidebar
        ui.common.Sidebar sidebar = new ui.common.Sidebar("Rufoof", this::logout);
        
        sidebar.addMenuButton("Search Books", () -> showCard(contentPanel, "Search"));
        sidebar.addMenuButton("My Borrows", () -> showCard(contentPanel, "MyBorrows"));
        sidebar.addMenuButton("My Library", () -> showCard(contentPanel, "MyLibrary"));
        sidebar.addMenuButton("Incoming Requests", () -> showCard(contentPanel, "Requests"));
        sidebar.addMenuButton("Profile", () -> showCard(contentPanel, "Profile"));

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void showCard(JPanel panel, String name) {
        CardLayout cl = (CardLayout) panel.getLayout();
        cl.show(panel, name);
    }

    private void logout() {
        new ui.auth.LoginScreen().setVisible(true);
        this.dispose();
    }
}
