package ui.user.general;

import javax.swing.*;
import java.awt.BorderLayout;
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
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.HEADER_FONT);

        // Borrower Tabs
        JPanel borrowerPanel = new JPanel(new BorderLayout());
        JTabbedPane borrowerTabs = new JTabbedPane();
        borrowerTabs.addTab("Search Books", new ui.user.borrower.BookSearchScreen(user));
        borrowerTabs.addTab("My Borrows", new ui.user.borrower.MyBorrowsScreen(user));
        borrowerPanel.add(borrowerTabs, BorderLayout.CENTER);

        // Lender Tabs
        JPanel lenderPanel = new JPanel(new BorderLayout());
        JTabbedPane lenderTabs = new JTabbedPane();
        lenderTabs.addTab("My Library", new ui.user.lender.MyLibraryScreen(user));
        lenderTabs.addTab("Incoming Requests", new ui.user.lender.IncomingRequestsScreen(user));
        lenderPanel.add(lenderTabs, BorderLayout.CENTER);

        // Profile Tab
        JPanel profilePanel = new ui.user.general.UserProfileScreen(user);

        tabbedPane.addTab("Borrow", borrowerPanel);
        tabbedPane.addTab("Lend", lenderPanel);
        tabbedPane.addTab("Profile", profilePanel);

        add(tabbedPane);
    }
}
