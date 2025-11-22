package ui.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import ui.common.Theme;
import ui.common.StyledButton;
import ui.common.UIUtils;
import models.User;
import models.MockData;

public class UserManagementScreen extends JPanel {
    private DefaultTableModel tableModel;

    public UserManagementScreen() {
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
        MockData.users.stream()
            .filter(u -> !u.getRole().equals("ADMIN"))
            .forEach(u -> tableModel.addRow(new Object[]{u.getName(), u.getEmail(), u.getRole()}));
    }

    private void removeUser(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) return;
        
        String email = (String) tableModel.getValueAt(row, 1);
        User userToRemove = MockData.users.stream()
            .filter(u -> u.getEmail().equals(email))
            .findFirst()
            .orElse(null);
            
        if (userToRemove != null) {
            MockData.users.remove(userToRemove);
            loadUsers();
            JOptionPane.showMessageDialog(this, "User removed.");
        }
    }
}
