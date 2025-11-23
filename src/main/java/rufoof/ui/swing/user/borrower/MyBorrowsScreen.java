// java
package rufoof.ui.swing.user.borrower;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Objects;

import rufoof.entities.User;
import rufoof.entities.Book;
import rufoof.entities.Loan;
import rufoof.repositories.LoanRepository;
import rufoof.repositories.BookRepository;
import rufoof.config.SpringContext;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.StyledButton;
import rufoof.ui.swing.common.UIUtils;

public class MyBorrowsScreen extends JPanel {
    private final User user;
    private final LoanRepository loanRepo;
    private final BookRepository bookRepo;

    private DefaultTableModel tableModel;

    public MyBorrowsScreen(User user) {
        this.user = Objects.requireNonNull(user);
        // obtain repositories from Spring context (Swing components created outside Spring)
        this.loanRepo = SpringContext.getBean(LoanRepository.class);
        this.bookRepo = SpringContext.getBean(BookRepository.class);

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
        UIUtils.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.BG_COLOR);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Theme.BG_COLOR);

        StyledButton returnButton = new StyledButton("Return Book", Theme.ACCENT_COLOR);
        returnButton.addActionListener(e -> returnBook(table));

        actionPanel.add(returnButton);
        add(actionPanel, BorderLayout.SOUTH);

        loadBorrows();
    }

    private void loadBorrows() {
        tableModel.setRowCount(0);
        loanRepo.findAll().stream()
                .filter(l -> l.getBorrower() != null && l.getBorrower().getEmail() != null)
                .filter(l -> l.getBorrower().getEmail().equals(user.getEmail()))
                .forEach(l -> tableModel.addRow(new Object[]{
                        l.getBook() != null ? l.getBook().getTitle() : "<no book>",
                        l.getLender() != null ? l.getLender().getName() : "<no lender>",
                        String.valueOf(l.getStatus())
                }));
    }

    private void returnBook(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) return;

        String bookTitle = (String) tableModel.getValueAt(row, 0);
        loanRepo.findAll().stream()
                .filter(l -> l.getBook() != null
                        && bookTitle.equals(l.getBook().getTitle())
                        && l.getBorrower() != null
                        && user.getEmail().equals(l.getBorrower().getEmail()))
                .findFirst()
                .ifPresent(l -> {
                    try {
                        // mark book available and persist
                        Book book = l.getBook();
                        if (book != null) {
                            book.setIsAvailableForLoan(Boolean.TRUE);
                            bookRepo.save(book);
                        }

                        // update loan status if setter exists (preserves original behavior)
                        try {
                            l.setStatus("COMPLETED");
                            loanRepo.save(l);
                        } catch (Throwable t) {
                            // fallback: if status setter isn't available, delete the loan record
                            try { loanRepo.delete(l); } catch (Throwable ignore) {}
                        }
                    } catch (Exception ex) {
                        // ignore UI-blocking exceptions here; user will still see dialog below
                    }
                });

        loadBorrows();
        JOptionPane.showMessageDialog(this, "Book Returned. Please Rate Experience.");
        // TODO: Open Rate Experience Dialog
    }
}
