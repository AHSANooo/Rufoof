package rufoof.ui.swing.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.StyledButton;
import rufoof.ui.swing.common.UIUtils;
import java.util.List;

import rufoof.config.SpringContext;
import rufoof.entities.User;
import rufoof.repositories.UserRepository;
import rufoof.services.UserService;


public class UserManagementScreen extends JPanel {
    private DefaultTableModel tableModel;
    private final UserRepository userRepo;
    private final UserService userService;

    public UserManagementScreen() {
        // obtain repository/service beans from Spring context
        this.userRepo = SpringContext.getBean(UserRepository.class);
        this.userService = SpringContext.getBean(UserService.class);

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        JLabel titleLabel = new JLabel("Manage Users");
        titleLabel.setFont(Theme.HEADER_FONT);
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Name", "Email", "Role"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        UIUtils.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.BG_COLOR);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Theme.BG_COLOR);

        StyledButton removeButton = new StyledButton("Remove User", Theme.ERROR_COLOR);
        removeButton.addActionListener(e -> removeUser(table));

        actionPanel.add(removeButton);
        add(actionPanel, BorderLayout.SOUTH);

        loadUsers();
    }

    private void loadUsers() {
        tableModel.setRowCount(0);
        List<User> users = userRepo.findAll();
        for (User u : users) {
            // skip admins from management list
            if (u.getRole() == User.Role.ADMIN) continue;
            String roleStr = u.getRole() != null ? u.getRole().name() : "";
            tableModel.addRow(new Object[]{u.getName(), u.getEmail(), roleStr});
        }
    }

    private void removeUser(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) return;

        String email = (String) tableModel.getValueAt(row, 1);
        userRepo.findByEmail(email).ifPresent(u -> {
            try {
                userRepo.delete(u);
                loadUsers();
                JOptionPane.showMessageDialog(this, "User removed.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to remove user: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

