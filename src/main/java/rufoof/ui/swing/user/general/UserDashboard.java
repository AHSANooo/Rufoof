package rufoof.ui.swing.user.general;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import rufoof.ui.swing.common.Theme;

import java.util.Objects;

import rufoof.entities.User;
import rufoof.ui.swing.common.Sidebar;
import rufoof.ui.swing.user.borrower.BookSearchScreen;
import rufoof.ui.swing.user.borrower.MyBorrowsScreen;
import rufoof.ui.swing.user.lender.MyLibraryScreen;
import rufoof.ui.swing.user.lender.IncomingRequestsScreen;
import rufoof.ui.swing.auth.LoginScreen;

public class UserDashboard extends JFrame {
    private final User user;

    public UserDashboard(User user) {
        this.user = Objects.requireNonNull(user, "user must not be null");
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

        // Screens (use fully-qualified imports)
        contentPanel.add(new BookSearchScreen(user), "Search");
        contentPanel.add(new MyBorrowsScreen(user), "MyBorrows");
        contentPanel.add(new MyLibraryScreen(user), "MyLibrary");
        contentPanel.add(new IncomingRequestsScreen(user), "Requests");
        contentPanel.add(new UserProfileScreen(user), "Profile");

        // Sidebar
        Sidebar sidebar = new Sidebar("Rufoof", this::logout);

        sidebar.addMenuButton("Search Books", () -> showCard(contentPanel, "Search"));
        sidebar.addMenuButton("My Borrows", () -> showCard(contentPanel, "MyBorrows"));
        sidebar.addMenuButton("My Library", () -> showCard(contentPanel, "MyLibrary"));
        sidebar.addMenuButton("Incoming Requests", () -> showCard(contentPanel, "Requests"));
        sidebar.addMenuButton("Profile", () -> showCard(contentPanel, "Profile"));

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // show default card
        showCard(contentPanel, "Search");
    }

    private void showCard(JPanel panel, String name) {
        if (panel == null || name == null) return;
        CardLayout cl = (CardLayout) panel.getLayout();
        cl.show(panel, name);
        panel.revalidate();
        panel.repaint();
    }

    private void logout() {
        // ensure logout / UI changes happen on EDT
        SwingUtilities.invokeLater(() -> {
            LoginScreen login = new LoginScreen();
            login.setVisible(true);
            this.dispose();
        });
    }
}
