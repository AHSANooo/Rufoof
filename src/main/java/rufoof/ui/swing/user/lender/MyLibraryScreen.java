// java
package rufoof.ui.swing.user.lender;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import rufoof.entities.Book;
import rufoof.entities.User;
import rufoof.services.BookService;
import rufoof.config.SpringContext;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.StyledButton;
import rufoof.ui.swing.common.UIUtils;

public class MyLibraryScreen extends JPanel {
    private final User user;
    private final BookService bookService;

    private DefaultTableModel tableModel;

    public MyLibraryScreen(User user) {
        this.user = user;
        // obtain BookService from Spring context (Swing components created outside Spring)
        this.bookService = SpringContext.getBean(BookService.class);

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

        StyledButton addButton = new StyledButton("Add New Book");
        addButton.addActionListener(e -> showAddBookDialog());

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(addButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Title", "Author", "Category", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        UIUtils.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.BG_COLOR);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        loadBooks();
    }

    private void loadBooks() {
        tableModel.setRowCount(0);
        List<Book> all = bookService.search("");
        all.stream()
                .filter(b -> b.getOwnerEmail() != null && b.getOwnerEmail().equals(user.getEmail()))
                .forEach(b -> tableModel.addRow(new Object[]{
                        b.getTitle(), b.getAuthor(), b.getGenre(), b.getIsAvailableForLoan() ? "Available" : "Lent"
                }));
    }

    private void showAddBookDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Book", true);
        dialog.setLayout(new GridLayout(4, 2, 10, 10));
        dialog.setSize(300, 250);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Theme.BG_COLOR);

        JTextField titleField = new JTextField(); UIUtils.styleTextField(titleField);
        JTextField authorField = new JTextField(); UIUtils.styleTextField(authorField);
        JTextField categoryField = new JTextField(); UIUtils.styleTextField(categoryField);

        JLabel l1 = new JLabel("Title:"); l1.setForeground(Theme.TEXT_COLOR);
        JLabel l2 = new JLabel("Author:"); l2.setForeground(Theme.TEXT_COLOR);
        JLabel l3 = new JLabel("Category:"); l3.setForeground(Theme.TEXT_COLOR);

        dialog.add(l1); dialog.add(titleField);
        dialog.add(l2); dialog.add(authorField);
        dialog.add(l3); dialog.add(categoryField);

        StyledButton saveButton = new StyledButton("Save", Theme.SUCCESS_COLOR);
        saveButton.addActionListener(e -> {
            Book newBook = new Book();
            newBook.setTitle(titleField.getText());
            newBook.setAuthor(authorField.getText());
            newBook.setGenre(categoryField.getText());
            newBook.setIsAvailableForLoan(true);
            newBook.setOwner(user);
            bookService.save(newBook);
            loadBooks();
            dialog.dispose();
        });

        dialog.add(new JLabel("")); dialog.add(saveButton);
        dialog.setVisible(true);
    }
}
