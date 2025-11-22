package ui.user.borrower;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;
import ui.common.Theme;
import ui.common.StyledButton;
import ui.common.UIUtils;
import models.Book;
import models.MockData;
import models.User;

public class BookSearchScreen extends JPanel {
    private User user;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public BookSearchScreen(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        // Search Bar
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(Theme.BG_COLOR);
        
        searchField = new JTextField();
        searchField.setFont(Theme.STANDARD_FONT);
        UIUtils.styleTextField(searchField);
        
        StyledButton searchButton = new StyledButton("Search");
        
        searchButton.addActionListener(e -> filterBooks());
        
        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        add(searchPanel, BorderLayout.NORTH);

        // Book List
        String[] columns = {"Title", "Author", "Category", "Availability"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        bookTable = new JTable(tableModel);
        UIUtils.styleTable(bookTable);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.getViewport().setBackground(Theme.BG_COLOR);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        // Actions
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Theme.BG_COLOR);
        
        StyledButton requestButton = new StyledButton("Request Loan", Theme.ACCENT_COLOR);
        requestButton.addActionListener(e -> requestLoan());
        
        actionPanel.add(requestButton);
        add(actionPanel, BorderLayout.SOUTH);

        loadBooks("");
    }

    private void loadBooks(String query) {
        tableModel.setRowCount(0);
        List<Book> filtered = MockData.books.stream()
            .filter(b -> b.getTitle().toLowerCase().contains(query.toLowerCase()) || 
                         b.getAuthor().toLowerCase().contains(query.toLowerCase()))
            .collect(Collectors.toList());
            
        for (Book b : filtered) {
            tableModel.addRow(new Object[]{b.getTitle(), b.getAuthor(), b.getCategory(), b.isAvailable() ? "Available" : "Borrowed"});
        }
    }

    private void filterBooks() {
        loadBooks(searchField.getText());
    }

    private void requestLoan() {
        int row = bookTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book.");
            return;
        }
        String title = (String) tableModel.getValueAt(row, 0);
        
        Book book = MockData.books.stream()
            .filter(b -> b.getTitle().equals(title))
            .findFirst()
            .orElse(null);

        if (book != null) {
            if (!book.isAvailable()) {
                JOptionPane.showMessageDialog(this, "Book is not available.");
                return;
            }
            if (book.getOwnerEmail().equals(user.getEmail())) {
                JOptionPane.showMessageDialog(this, "You cannot borrow your own book.");
                return;
            }

            User lender = MockData.users.stream()
                .filter(u -> u.getEmail().equals(book.getOwnerEmail()))
                .findFirst()
                .orElse(null);

            MockData.loans.add(new models.Loan(book, user, lender));
            JOptionPane.showMessageDialog(this, "Loan requested for: " + title);
            loadBooks(searchField.getText());
        }
    }
}
