package com.rufoof.controllers;

import com.rufoof.dao.BookDAO;
import com.rufoof.dao.NotificationDAO;
import com.rufoof.models.Notification;
import java.time.LocalDateTime;
import com.rufoof.dao.LoanDAO;
import com.rufoof.dao.UserDAO;
import com.rufoof.models.Book;
import com.rufoof.models.Loan;
import com.rufoof.models.User;
import com.rufoof.services.AuthService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class LoanHistoryController {

    @FXML
    private Label titleLabel;

    @FXML
    private TableView<Loan> historyTable;

    @FXML
    private TableColumn<Loan, Integer> loanIdColumn;

    @FXML
    private TableColumn<Loan, String> bookTitleColumn;

    @FXML
    private TableColumn<Loan, String> borrowerColumn;

    @FXML
    private TableColumn<Loan, String> lenderColumn;

    @FXML
    private TableColumn<Loan, String> loanDateColumn;

    @FXML
    private TableColumn<Loan, String> dueDateColumn;

    @FXML
    private TableColumn<Loan, String> returnDateColumn;

    @FXML
    private TableColumn<Loan, String> statusColumn;

    @FXML
    private ComboBox<String> filterComboBox;

    @FXML
    private Button demandBookBackButton;

    @FXML
    private Button closeButton;

    private LoanDAO loanDAO;
    private BookDAO bookDAO;
    private UserDAO userDAO;
    private User currentUser;
    private String viewType; // "borrower" or "lender"

    @FXML
    public void initialize() {
        loanDAO = new LoanDAO();
        bookDAO = new BookDAO();
        userDAO = new UserDAO();
        currentUser = AuthService.getCurrentUser();

        // Initialize table columns
        loanIdColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getLoanId()).asObject());

        bookTitleColumn.setCellValueFactory(cellData -> {
            int bookId = cellData.getValue().getBookId();
            Book book = bookDAO.getBookById(bookId);
            return new SimpleStringProperty(book != null ? book.getTitle() : "N/A");
        });

        borrowerColumn.setCellValueFactory(cellData -> {
            int borrowerId = cellData.getValue().getBorrowerId();
            User borrower = userDAO.getUserById(borrowerId);
            return new SimpleStringProperty(borrower != null ? borrower.getFullName() : "Unknown");
        });

        lenderColumn.setCellValueFactory(cellData -> {
            int lenderId = cellData.getValue().getLenderId();
            User lender = userDAO.getUserById(lenderId);
            return new SimpleStringProperty(lender != null ? lender.getFullName() : "Unknown");
        });

        loanDateColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getLoanDate() != null ?
                        cellData.getValue().getLoanDate().toLocalDate().toString() : "N/A"));

        dueDateColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDueDate() != null ?
                        cellData.getValue().getDueDate().toLocalDate().toString() : "N/A"));

        returnDateColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getReturnDate() != null ?
                        cellData.getValue().getReturnDate().toLocalDate().toString() : "Not Returned"));

        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus().name()));

        // Initialize filter
        filterComboBox.getItems().addAll("All", "PENDING", "APPROVED", "ON_LOAN", "RETURNED", "REJECTED", "OVERDUE");
        filterComboBox.setValue("All");
        filterComboBox.setOnAction(e -> applyFilter());
    }

    public void setViewType(String type) {
        this.viewType = type;
        if ("borrower".equals(type)) {
            titleLabel.setText("My Borrowing History");
            lenderColumn.setVisible(true);
            borrowerColumn.setVisible(false);
            demandBookBackButton.setVisible(false);  // Hide for borrowers
        } else {
            titleLabel.setText("My Lending History");
            lenderColumn.setVisible(false);
            borrowerColumn.setVisible(true);
            demandBookBackButton.setVisible(true);  // Show for lenders
        }
        loadHistory();
    }

    private void loadHistory() {
        if (currentUser == null) return;

        List<Loan> loans;
        if ("borrower".equals(viewType)) {
            loans = loanDAO.getLoansByBorrower(currentUser.getUserId());
        } else {
            loans = loanDAO.getLoansByLender(currentUser.getUserId());
        }

        ObservableList<Loan> loansList = FXCollections.observableArrayList(loans);
        historyTable.setItems(loansList);
    }

    private void applyFilter() {
        if (currentUser == null) return;

        String filter = filterComboBox.getValue();
        List<Loan> allLoans;

        if ("borrower".equals(viewType)) {
            allLoans = loanDAO.getLoansByBorrower(currentUser.getUserId());
        } else {
            allLoans = loanDAO.getLoansByLender(currentUser.getUserId());
        }

        ObservableList<Loan> filteredLoans = FXCollections.observableArrayList();

        for (Loan loan : allLoans) {
            if (filter.equals("All") || loan.getStatus().name().equals(filter)) {
                filteredLoans.add(loan);
            }
        }

        historyTable.setItems(filteredLoans);
    }

    @FXML
    private void handleViewDetails(ActionEvent event) {
        Loan selectedLoan = historyTable.getSelectionModel().getSelectedItem();
        if (selectedLoan == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a loan to view details");
            return;
        }

        Book book = bookDAO.getBookById(selectedLoan.getBookId());
        User borrower = userDAO.getUserById(selectedLoan.getBorrowerId());
        User lender = userDAO.getUserById(selectedLoan.getLenderId());

        String details = String.format(
                "Loan Details\n\n" +
                        "Loan ID: %d\n" +
                        "Book: %s\n" +
                        "Author: %s\n" +
                        "Borrower: %s\n" +
                        "Lender: %s\n" +
                        "Loan Date: %s\n" +
                        "Due Date: %s\n" +
                        "Return Date: %s\n" +
                        "Status: %s",
                selectedLoan.getLoanId(),
                book != null ? book.getTitle() : "N/A",
                book != null ? book.getAuthor() : "N/A",
                borrower != null ? borrower.getFullName() : "Unknown",
                lender != null ? lender.getFullName() : "Unknown",
                selectedLoan.getLoanDate() != null ? selectedLoan.getLoanDate().toString() : "N/A",
                selectedLoan.getDueDate() != null ? selectedLoan.getDueDate().toString() : "N/A",
                selectedLoan.getReturnDate() != null ? selectedLoan.getReturnDate().toString() : "Not Returned",
                selectedLoan.getStatus().name()
        );

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Loan Details");
        alert.setHeaderText("Loan #" + selectedLoan.getLoanId());
        alert.setContentText(details);
        alert.showAndWait();
    }

    @FXML
    private void handleClose(ActionEvent event) {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void handleDemandBookBack(ActionEvent event) {
        Loan selectedLoan = historyTable.getSelectionModel().getSelectedItem();
        if (selectedLoan == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a loan to demand book back");
            return;
        }

        // Only lender can demand back
        if ("lender".equals(viewType)) {
            if (selectedLoan.getStatus() != Loan.LoanStatus.ON_LOAN) {
                showAlert(Alert.AlertType.WARNING, "Invalid Action",
                        "Can only demand back books that are currently on loan");
                return;
            }

            Book book = bookDAO.getBookById(selectedLoan.getBookId());
            User borrower = userDAO.getUserById(selectedLoan.getBorrowerId());

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Demand Book Back");
            confirmation.setHeaderText("Request Immediate Return");
            confirmation.setContentText(String.format(
                    "Book: %s\n" +
                            "Borrower: %s\n" +
                            "Current Due Date: %s\n\n" +
                            "This will set the due date to tomorrow and notify the borrower.\n" +
                            "Are you sure?",
                    book != null ? book.getTitle() : "N/A",
                    borrower != null ? borrower.getFullName() : "Unknown",
                    selectedLoan.getDueDate().toLocalDate()
            ));

            var result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // Set due date to tomorrow
                selectedLoan.setDueDate(LocalDateTime.now().plusDays(1));

                LoanDAO loanDAO = new LoanDAO();
                if (loanDAO.updateLoan(selectedLoan)) {
                    // Create notification for borrower
                    NotificationDAO notificationDAO = new NotificationDAO();
                    Notification notification = new Notification();
                    notification.setUserId(selectedLoan.getBorrowerId());
                    notification.setTitle("⚠️ URGENT: Book Return Required");
                    notification.setMessage(String.format(
                            "The lender has requested immediate return of:\n" +
                                    "Book: %s\n" +
                                    "New Due Date: %s\n\n" +
                                    "Please return the book as soon as possible!",
                            book != null ? book.getTitle() : "Book",
                            selectedLoan.getDueDate().toLocalDate()
                    ));
                    notification.setNotificationType("DEMAND_BACK");
                    notificationDAO.createNotification(notification);

                    showAlert(Alert.AlertType.INFORMATION, "Success",
                            "Book return demanded successfully!\n" +
                                    "Due date set to tomorrow.\n" +
                                    "Borrower has been notified.");

                    // Reload table
                    if ("borrower".equals(viewType)) {
                        setViewType("borrower");
                    } else {
                        setViewType("lender");
                    }
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to demand book back");
                }
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Not Allowed",
                    "Only lenders can demand books back");
        }
    }



}