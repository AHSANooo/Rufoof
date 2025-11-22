package ui.admin;

import javax.swing.*;
import ui.common.Theme;
import models.User;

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
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.HEADER_FONT);

        tabbedPane.addTab("Manage Users", new ui.admin.UserManagementScreen());
        tabbedPane.addTab("View Suggestions", new ui.admin.SuggestionsScreen());

        add(tabbedPane);
    }
}
