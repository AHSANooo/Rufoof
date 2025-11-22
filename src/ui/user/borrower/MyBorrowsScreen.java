package ui.user.borrower;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import ui.common.Theme;
import models.User;

public class MyBorrowsScreen extends JPanel {
    private User user;

    private DefaultTableModel tableModel;

    public MyBorrowsScreen(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        JLabel titleLabel = new JLabel("My Borrowed Books");
        titleLabel.setFont(Theme.HEADER_FONT);
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Book", "Lender", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setFont(Theme.STANDARD_FONT);
        table.setRowHeight(25);
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Theme.BG_COLOR);
        
        JButton returnButton = new JButton("Return Book");
        returnButton.setBackground(Theme.ACCENT_COLOR);
        returnButton.setForeground(Color.WHITE);
        returnButton.addActionListener(e -> returnBook(table));
        
        actionPanel.add(returnButton);
        add(actionPanel, BorderLayout.SOUTH);

        loadBorrows();
    }

    private void loadBorrows() {
        tableModel.setRowCount(0);
        models.MockData.loans.stream()
            .filter(l -> l.getBorrower().getEmail().equals(user.getEmail()))
            .forEach(l -> tableModel.addRow(new Object[]{
                l.getBook().getTitle(), l.getLender().getName(), l.getStatus()
            }));
    }

    private void returnBook(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) return;
        
        String bookTitle = (String) tableModel.getValueAt(row, 0);
        models.MockData.loans.stream()
            .filter(l -> l.getBook().getTitle().equals(bookTitle) && l.getBorrower().getEmail().equals(user.getEmail()))
            .findFirst()
            .ifPresent(l -> {
                l.setStatus("COMPLETED");
                l.getBook().setAvailable(true);
            });
            
        loadBorrows();
        JOptionPane.showMessageDialog(this, "Book Returned. Please Rate Experience.");
        // TODO: Open Rate Experience Dialog
    }
}
