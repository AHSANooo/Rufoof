package rufoof.ui.swing.user.lender;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.StyledButton;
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

public class IncomingRequestsScreen extends JPanel {
    private final User user;
    private final LoanRepository loanRepo;
    private final BookRepository bookRepo;

    private DefaultTableModel tableModel;

    public IncomingRequestsScreen(User user) {
        this.user = Objects.requireNonNull(user);
        // obtain repositories from Spring since this Swing UI is created outside Spring
        this.loanRepo = SpringContext.getBean(LoanRepository.class);
        this.bookRepo = SpringContext.getBean(BookRepository.class);

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        JLabel titleLabel = new JLabel("Incoming Loan Requests");
        titleLabel.setFont(Theme.HEADER_FONT);
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Book", "Borrower", "Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        UIUtils.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.BG_COLOR);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Theme.BG_COLOR);

        StyledButton approveButton = new StyledButton("Approve", Theme.SUCCESS_COLOR);
        approveButton.addActionListener(e -> processRequest(table, true));

        StyledButton rejectButton = new StyledButton("Reject", Theme.ERROR_COLOR);
        rejectButton.addActionListener(e -> processRequest(table, false));

        actionPanel.add(approveButton);
        actionPanel.add(rejectButton);
        add(actionPanel, BorderLayout.SOUTH);

        loadRequests();
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        loanRepo.findAll().stream()
                .filter(l -> l != null
                        && l.getLender() != null
                        && l.getLender().getEmail() != null
                        && l.getLender().getEmail().equals(user.getEmail())
                        && "PENDING".equals(l.getStatusString()))
                .forEach(l -> tableModel.addRow(new Object[]{
                        l.getBook() != null ? l.getBook().getTitle() : "<no book>",
                        l.getBorrower() != null ? l.getBorrower().getName() : "<no borrower>",
                        l.getIssueDate() != null ? l.getIssueDate().toString() : "",
                        l.getStatusString()
                }));
    }

    private void processRequest(JTable table, boolean approve) {
        int row = table.getSelectedRow();
        if (row == -1) return;

        String bookTitle = (String) tableModel.getValueAt(row, 0);
        String borrowerName = (String) tableModel.getValueAt(row, 1);

        loanRepo.findAll().stream()
                .filter(l -> l != null
                        && l.getBook() != null
                        && bookTitle.equals(l.getBook().getTitle())
                        && l.getLender() != null
                        && l.getLender().getEmail() != null
                        && l.getLender().getEmail().equals(user.getEmail())
                        && l.getBorrower() != null
                        && (borrowerName == null || borrowerName.equals(l.getBorrower().getName()))
                        && "PENDING".equals(l.getStatusString()))
                .findFirst()
                .ifPresent(l -> {
                    // update loan status
                    l.setStatus(approve ? "ACTIVE" : "COMPLETE");
                    // if approving, mark book unavailable
                    Book book = l.getBook();
                    if (approve && book != null) {
                        try {
                            book.setIsAvailableForLoan(Boolean.FALSE);
                            bookRepo.save(book);
                        } catch (Exception ignore) {}
                    }

                    try {
                        loanRepo.save(l);
                    } catch (Exception ignore) {}
                });

        loadRequests();
        JOptionPane.showMessageDialog(this, "Request " + (approve ? "Approved" : "Rejected"));
    }
}
