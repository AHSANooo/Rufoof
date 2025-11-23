// java
package rufoof.ui.swing.user.borrower;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import rufoof.entities.Book;
import rufoof.entities.User;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.StyledButton;
import rufoof.ui.swing.common.UIUtils;
import rufoof.ui.swing.model.UserInfo;
import rufoof.services.BookService;
import rufoof.services.LoanService;
import rufoof.config.SpringContext;


public class BookSearchScreen extends JPanel {
    private User user;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private final BookService bookService;
    private final LoanService loanService;

    public BookSearchScreen(User user) {
        this.user = user;
        // obtain services from Spring
        this.bookService = SpringContext.getBean(BookService.class);
        this.loanService = SpringContext.getBean(LoanService.class);

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        // (UI setup is unchanged)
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

        String[] columns = {"Title", "Author", "Category", "Availability"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        bookTable = new JTable(tableModel);
        UIUtils.styleTable(bookTable);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.getViewport().setBackground(Theme.BG_COLOR);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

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
        List<Book> filtered = bookService.search(query);
        for (Book b : filtered) {
            tableModel.addRow(new Object[]{
                    b.getTitle(),
                    b.getAuthor(),
                    b.getISBN(),
                    b.getIsAvailableForLoan() != null && b.getIsAvailableForLoan() ? "Available" : "Borrowed"
            });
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

        Book book = bookService.findByTitle(title).orElse(null);

        if (book != null) {
            if (book.getIsAvailableForLoan() == null || !book.getIsAvailableForLoan()) {
                JOptionPane.showMessageDialog(this, "Book is not available.");
                return;
            }
            if (book.getOwnerEmail() != null && book.getOwnerEmail().equals(user.getEmail())) {
                JOptionPane.showMessageDialog(this, "You cannot borrow your own book.");
                return;
            }
            try {
                // use domain User directly (assumes user has an id)
                loanService.requestLoan(user.getId(), book.getId());
                JOptionPane.showMessageDialog(this, "Loan requested for: " + title);
                loadBooks(searchField.getText());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to request loan: " + ex.getMessage());
            }
        }
    }
}
