package ui.user.lender;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import ui.common.Theme;
import models.User;

public class MyLibraryScreen extends JPanel {
    private User user;

    private DefaultTableModel tableModel;

    public MyLibraryScreen(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        // Header / Actions
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.BG_COLOR);
        
        JLabel titleLabel = new JLabel("My Books");
        titleLabel.setFont(Theme.HEADER_FONT);
        
        JButton addButton = new JButton("Add New Book");
        addButton.setBackground(Theme.PRIMARY_COLOR);
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> showAddBookDialog());
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(addButton, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Title", "Author", "Category", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setFont(Theme.STANDARD_FONT);
        table.setRowHeight(25);
        
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        loadBooks();
    }

    private void loadBooks() {
        tableModel.setRowCount(0);
        models.MockData.books.stream()
            .filter(b -> b.getOwnerEmail().equals(user.getEmail()))
            .forEach(b -> tableModel.addRow(new Object[]{
                b.getTitle(), b.getAuthor(), b.getCategory(), b.isAvailable() ? "Available" : "Lent"
            }));
    }

    private void showAddBookDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Book", true);
        dialog.setLayout(new GridLayout(4, 2, 10, 10));
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(this);

        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField categoryField = new JTextField();

        dialog.add(new JLabel("Title:")); dialog.add(titleField);
        dialog.add(new JLabel("Author:")); dialog.add(authorField);
        dialog.add(new JLabel("Category:")); dialog.add(categoryField);

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            models.MockData.books.add(new models.Book(
                titleField.getText(), authorField.getText(), categoryField.getText(), true, user.getEmail()
            ));
            loadBooks();
            dialog.dispose();
        });

        dialog.add(new JLabel("")); dialog.add(saveButton);
        dialog.setVisible(true);
    }
}
