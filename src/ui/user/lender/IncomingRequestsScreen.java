package ui.user.lender;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import ui.common.Theme;
import ui.common.StyledButton;
import ui.common.UIUtils;
import models.User;

public class IncomingRequestsScreen extends JPanel {
    private User user;

    private DefaultTableModel tableModel;

    public IncomingRequestsScreen(User user) {
        this.user = user;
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
        models.MockData.loans.stream()
            .filter(l -> l.getLender().getEmail().equals(user.getEmail()) && l.getStatus().equals("PENDING"))
            .forEach(l -> tableModel.addRow(new Object[]{
                l.getBook().getTitle(), l.getBorrower().getName(), l.getStatus()
            }));
    }

    private void processRequest(JTable table, boolean approve) {
        int row = table.getSelectedRow();
        if (row == -1) return;
        
        // In a real app we'd map row to ID, here we just find the matching loan
        // This is a simplification
        String bookTitle = (String) tableModel.getValueAt(row, 0);
        models.MockData.loans.stream()
            .filter(l -> l.getBook().getTitle().equals(bookTitle) && l.getLender().getEmail().equals(user.getEmail()))
            .findFirst()
            .ifPresent(l -> {
                l.setStatus(approve ? "ACTIVE" : "REJECTED");
                if (approve) l.getBook().setAvailable(false);
            });
            
        loadRequests();
        JOptionPane.showMessageDialog(this, "Request " + (approve ? "Approved" : "Rejected"));
    }
}
