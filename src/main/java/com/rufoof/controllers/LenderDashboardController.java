package com.rufoof.controllers;

import com.rufoof.dao.*;

import java.util.ArrayList;
import com.rufoof.dao.FineDAO;
import com.rufoof.dao.NotificationDAO;
import com.rufoof.models.Notification;

import com.rufoof.models.Fine;
import com.rufoof.models.Book;
import com.rufoof.models.Fine;
import com.rufoof.models.Notification;
import com.rufoof.models.Loan;
import com.rufoof.models.User;
import com.rufoof.services.AuthService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class LenderDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label totalBooksLabel;

    @FXML
    private Label availableBooksLabel;

    @FXML
    private TableView<Fine> pendingFinesTable;

    @FXML
    private TableColumn<Fine, Integer> fineIdColumn;

    @FXML
    private TableColumn<Fine, String> fineBorrowerColumn;

    @FXML
    private TableColumn<Fine, String> fineBookColumn;

    @FXML
    private TableView<Notification> renewalRequestsTable;

    @FXML
    private TableColumn<Notification, Integer> renewalNotifIdColumn;

    @FXML
    private TableColumn<Notification, String> renewalBorrowerColumn;

    @FXML
    private TableColumn<Notification, String> renewalMessageColumn;

    @FXML
    private Button approveRenewalButton;

    @FXML
    private Button rejectRenewalButton;


    @FXML
    private TableColumn<Fine, Double> fineAmountColumn;

    @FXML
    private TableColumn<Fine, String> fineReasonColumn;

    @FXML
    private Button confirmFineButton;

    private FineDAO fineDAO;


    @FXML
    private Label onLoanBooksLabel;

    @FXML
    private TableView<Book> myBooksTable;

    @FXML
    private TableColumn<Book, Integer> bookIdColumn;

    @FXML
    private TableColumn<Book, String> titleColumn;

    @FXML
    private TableColumn<Book, String> authorColumn;

    @FXML
    private TableColumn<Book, String> genreColumn;

    @FXML
    private TableColumn<Book, String> statusColumn;

    @FXML
    private TableView<Loan> loanRequestsTable;

    @FXML
    private TableColumn<Loan, Integer> loanIdColumn;

    @FXML
    private TableColumn<Loan, String> bookTitleColumn;

    @FXML
    private TableColumn<Loan, String> borrowerColumn;

    @FXML
    private TableColumn<Loan, String> requestDateColumn;

    @FXML
    private TableColumn<Loan, String> loanStatusColumn;

    @FXML
    private Button addBookButton;

    @FXML
    private Button editBookButton;

    @FXML
    private Button removeBookButton;

    @FXML
    private Button approveRequestButton;

    @FXML
    private Button rejectRequestButton;

    @FXML
    private Button logoutButton;

    private BookDAO bookDAO;
    private LoanDAO loanDAO;
    private User currentUser;

    @FXML
    public void initialize() {
        bookDAO = new BookDAO();
        loanDAO = new LoanDAO();
        fineDAO = new FineDAO();
        currentUser = AuthService.getCurrentUser();
        // Check for urgent notifications
        checkUrgentNotifications();

        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getFullName());
        }

        // Initialize My Books table columns
        bookIdColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getBookId()).asObject());

        titleColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTitle()));

        authorColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAuthor()));

        genreColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getGenre()));

        statusColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus().name()));

        // Initialize Loan Requests table columns
        loanIdColumn.setCellValueFactory(new PropertyValueFactory<>("loanId"));

        bookTitleColumn.setCellValueFactory(cellData -> {
            int bookId = cellData.getValue().getBookId();
            Book book = bookDAO.getBookById(bookId);
            return new javafx.beans.property.SimpleStringProperty(book != null ? book.getTitle() : "N/A");
        });

        borrowerColumn.setCellValueFactory(cellData -> {
            // Will implement with UserDAO later
            return new javafx.beans.property.SimpleStringProperty("User #" + cellData.getValue().getBorrowerId());
        });

        requestDateColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getLoanDate() != null ?
                                cellData.getValue().getLoanDate().toString() : "N/A"));

        loanStatusColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus().name()));



        // Initialize Pending Fines table columns (add after loan requests table initialization)
        fineIdColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getFineId()).asObject());

        fineBorrowerColumn.setCellValueFactory(cellData -> {
            int userId = cellData.getValue().getUserId();
            User user = new UserDAO().getUserById(userId);
            return new javafx.beans.property.SimpleStringProperty(user != null ? user.getFullName() : "Unknown");
        });

        fineBookColumn.setCellValueFactory(cellData -> {
            int loanId = cellData.getValue().getLoanId();
            Loan loan = loanDAO.getLoanById(loanId);
            if (loan != null) {
                Book book = bookDAO.getBookById(loan.getBookId());
                return new javafx.beans.property.SimpleStringProperty(book != null ? book.getTitle() : "N/A");
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });

        // Initialize Renewal Requests table
        renewalNotifIdColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getNotificationId()).asObject());

        renewalBorrowerColumn.setCellValueFactory(cellData -> {
            String message = cellData.getValue().getMessage();
            return new javafx.beans.property.SimpleStringProperty(
                    message.contains("Borrower") ? message.split("requests")[0].replace("Borrower", "").trim() : "Unknown");
        });

        renewalMessageColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMessage()));

// Load renewal requests
        loadRenewalRequests();




        fineAmountColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getAmount()).asObject());

        fineReasonColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getReason()));

// Load pending fines
        loadPendingFines();







        // Load data
        loadMyBooks();
        loadLoanRequests();
        updateStatistics();
    }

    private void loadMyBooks() {
        if (currentUser != null) {
            List<Book> books = bookDAO.getBooksByOwner(currentUser.getUserId());
            ObservableList<Book> booksList = FXCollections.observableArrayList(books);
            myBooksTable.setItems(booksList);
        }
    }

    private void loadLoanRequests() {
        if (currentUser != null) {
            List<Loan> loans = loanDAO.getLoansByLender(currentUser.getUserId());
            // Filter only pending loans
            List<Loan> pendingLoans = loans.stream()
                    .filter(loan -> loan.getStatus() == Loan.LoanStatus.PENDING)
                    .toList();
            ObservableList<Loan> loansList = FXCollections.observableArrayList(pendingLoans);
            loanRequestsTable.setItems(loansList);
        }
    }

    private void updateStatistics() {
        if (currentUser != null) {
            List<Book> allBooks = bookDAO.getBooksByOwner(currentUser.getUserId());
            int total = allBooks.size();
            long available = allBooks.stream().filter(b -> b.getStatus() == Book.BookStatus.AVAILABLE).count();
            long onLoan = allBooks.stream().filter(b -> b.getStatus() == Book.BookStatus.ON_LOAN).count();

            totalBooksLabel.setText(String.valueOf(total));
            availableBooksLabel.setText(String.valueOf(available));
            onLoanBooksLabel.setText(String.valueOf(onLoan));
        }
    }

    @FXML
    private void handleAddBook(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/add_book.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add New Book");
            stage.setScene(new Scene(root, 600, 700));
            stage.showAndWait();

            // Refresh after adding
            loadMyBooks();
            updateStatistics();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open Add Book window");
        }
    }

    @FXML
    private void handleEditBook(ActionEvent event) {
        Book selectedBook = myBooksTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a book to edit");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/edit_book.fxml"));
            Parent root = loader.load();

            EditBookController controller = loader.getController();
            controller.setBook(selectedBook);

            Stage stage = new Stage();
            stage.setTitle("Edit Book");
            stage.setScene(new Scene(root, 600, 700));
            stage.showAndWait();

            // Refresh after editing
            loadMyBooks();
            updateStatistics();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open Edit Book window");
        }
    }

    @FXML
    private void handleRemoveBook(ActionEvent event) {
        Book selectedBook = myBooksTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a book to remove");
            return;
        }

        if (selectedBook.getStatus() == Book.BookStatus.ON_LOAN) {
            showAlert(Alert.AlertType.ERROR, "Cannot Remove",
                    "Cannot remove a book that is currently on loan");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Remove Book");
        confirmation.setHeaderText("Remove: " + selectedBook.getTitle());
        confirmation.setContentText("Are you sure you want to remove this book from circulation?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (bookDAO.deleteBook(selectedBook.getBookId())) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Book removed successfully!");
                loadMyBooks();
                updateStatistics();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to remove book");
            }
        }
    }

    @FXML
    private void handleApproveRequest(ActionEvent event) {
        Loan selectedLoan = loanRequestsTable.getSelectionModel().getSelectedItem();
        if (selectedLoan == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a loan request to approve");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Approve Loan Request");
        confirmation.setHeaderText("Approve loan for book ID: " + selectedLoan.getBookId());
        confirmation.setContentText("Are you sure you want to approve this loan request?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Update loan status to APPROVED/ON_LOAN
            if (loanDAO.updateLoanStatus(selectedLoan.getLoanId(), Loan.LoanStatus.ON_LOAN)) {
                // Update book status to ON_LOAN
                bookDAO.updateBookStatus(selectedLoan.getBookId(), Book.BookStatus.ON_LOAN);

                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Loan request approved! Please arrange book handover with borrower.");
                loadLoanRequests();
                loadMyBooks();
                updateStatistics();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to approve loan request");
            }
        }
    }

    @FXML
    private void handleRejectRequest(ActionEvent event) {
        Loan selectedLoan = loanRequestsTable.getSelectionModel().getSelectedItem();
        if (selectedLoan == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a loan request to reject");
            return;
        }

        TextInputDialog reasonDialog = new TextInputDialog();
        reasonDialog.setTitle("Reject Loan Request");
        reasonDialog.setHeaderText("Reject loan for book ID: " + selectedLoan.getBookId());
        reasonDialog.setContentText("Please enter rejection reason:");

        Optional<String> reasonResult = reasonDialog.showAndWait();
        if (reasonResult.isPresent() && !reasonResult.get().isEmpty()) {
            if (loanDAO.updateLoanStatus(selectedLoan.getLoanId(), Loan.LoanStatus.REJECTED)) {
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Loan request rejected.\nReason: " + reasonResult.get());
                loadLoanRequests();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to reject loan request");
            }
        }
    }

    @FXML
    private void handleViewLoanHistory(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/loan_history.fxml"));
            Parent root = loader.load();

            LoanHistoryController controller = loader.getController();
            controller.setViewType("lender");

            Stage stage = new Stage();
            stage.setTitle("My Lending History");
            stage.setScene(new Scene(root, 900, 600));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open loan history");
        }
    }


    @FXML
    private void handleLogout(ActionEvent event) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Logout");
        confirmation.setHeaderText("Confirm Logout");
        confirmation.setContentText("Are you sure you want to logout?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            AuthService authService = new AuthService();
            authService.logout();

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
                Parent root = loader.load();

                Stage stage = (Stage) logoutButton.getScene().getWindow();
                stage.setScene(new Scene(root, 1024, 768));
                stage.setTitle("Rufoof - Login");
            } catch (IOException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Could not return to login screen");
            }
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }


    private void loadPendingFines() {
        if (currentUser != null) {
            List<Loan> myLoans = loanDAO.getLoansByLender(currentUser.getUserId());
            List<Fine> allPendingFines = new ArrayList<>();

            for (Loan loan : myLoans) {
                Fine fine = fineDAO.getFineByLoan(loan.getLoanId());
                if (fine != null && fine.getStatus() == Fine.FineStatus.UNPAID) {
                    allPendingFines.add(fine);
                }
            }

            ObservableList<Fine> finesList = FXCollections.observableArrayList(allPendingFines);
            pendingFinesTable.setItems(finesList);
        }
    }

    @FXML
    private void handleConfirmFine(ActionEvent event) {
        Fine selectedFine = pendingFinesTable.getSelectionModel().getSelectedItem();
        if (selectedFine == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a fine to confirm");
            return;
        }

        Loan loan = loanDAO.getLoanById(selectedFine.getLoanId());
        Book book = loan != null ? bookDAO.getBookById(loan.getBookId()) : null;
        User borrower = new UserDAO().getUserById(selectedFine.getUserId());

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Fine Payment");
        confirmation.setHeaderText("Confirm Payment of Rs. " + selectedFine.getAmount());
        confirmation.setContentText(String.format(
                "Borrower: %s\n" +
                        "Book: %s\n" +
                        "Fine Amount: Rs. %.2f\n\n" +
                        "Has the borrower paid this fine to you?",
                borrower != null ? borrower.getFullName() : "Unknown",
                book != null ? book.getTitle() : "N/A",
                selectedFine.getAmount()
        ));

        ButtonType confirmButton = new ButtonType("Confirm Payment");
        ButtonType cancelButton = new ButtonType("Not Yet", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmation.getButtonTypes().setAll(confirmButton, cancelButton);

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == confirmButton) {
            // Update fine status to PAID
            if (fineDAO.updateFineStatus(selectedFine.getFineId(), Fine.FineStatus.PAID)) {
                // Now mark book as available since fine is paid
                if (loan != null) {
                    bookDAO.updateBookStatus(loan.getBookId(), Book.BookStatus.AVAILABLE);
                }

                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Fine payment confirmed!\nBook is now available again.");

                loadPendingFines();
                loadMyBooks();
                updateStatistics();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to confirm fine payment");
            }
        }
    }


    @FXML
    private void handleBackToSelection(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard_selection.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Rufoof - Select Dashboard");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load dashboard selection");
        }
    }

    private void loadRenewalRequests() {
        if (currentUser != null) {
            NotificationDAO notificationDAO = new NotificationDAO();
            List<Notification> allNotifications = notificationDAO.getNotificationsByUser(currentUser.getUserId());

            List<Notification> renewalRequests = allNotifications.stream()
                    .filter(n -> "RENEWAL_REQUEST".equals(n.getNotificationType()) && !n.isRead())
                    .toList();

            ObservableList<Notification> requestsList = FXCollections.observableArrayList(renewalRequests);
            renewalRequestsTable.setItems(requestsList);
        }
    }

    @FXML
    private void handleApproveRenewal(ActionEvent event) {
        Notification selectedNotif = renewalRequestsTable.getSelectionModel().getSelectedItem();
        if (selectedNotif == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a renewal request to approve");
            return;
        }

        // Extract loan ID from message
        String message = selectedNotif.getMessage();
        int loanId = extractLoanIdFromMessage(message);

        if (loanId == -1) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not find loan information");
            return;
        }

        Loan loan = loanDAO.getLoanById(loanId);
        if (loan != null) {
            // Extend due date by 5 days
            loan.setDueDate(loan.getDueDate().plusDays(5));

            if (loanDAO.updateLoan(loan)) {
                // Mark notification as read
                NotificationDAO notificationDAO = new NotificationDAO();
                notificationDAO.markAsRead(selectedNotif.getNotificationId());

                // Notify borrower
                Notification borrowerNotif = new Notification();
                borrowerNotif.setUserId(loan.getBorrowerId());
                borrowerNotif.setTitle("Renewal Approved");
                borrowerNotif.setMessage("Your loan renewal has been approved!\nNew due date: " +
                        loan.getDueDate().toLocalDate());
                borrowerNotif.setNotificationType("RENEWAL_APPROVED");
                notificationDAO.createNotification(borrowerNotif);

                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Renewal approved! Due date extended by 5 days.");
                loadRenewalRequests();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to approve renewal");
            }
        }
    }

    @FXML
    private void handleRejectRenewal(ActionEvent event) {
        Notification selectedNotif = renewalRequestsTable.getSelectionModel().getSelectedItem();
        if (selectedNotif == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a renewal request to reject");
            return;
        }

        TextInputDialog reasonDialog = new TextInputDialog();
        reasonDialog.setTitle("Reject Renewal");
        reasonDialog.setHeaderText("Reject Renewal Request");
        reasonDialog.setContentText("Reason for rejection:");

        Optional<String> reasonResult = reasonDialog.showAndWait();
        if (reasonResult.isPresent() && !reasonResult.get().isEmpty()) {
            String message = selectedNotif.getMessage();
            int loanId = extractLoanIdFromMessage(message);

            if (loanId != -1) {
                Loan loan = loanDAO.getLoanById(loanId);
                if (loan != null) {
                    // Mark notification as read
                    NotificationDAO notificationDAO = new NotificationDAO();
                    notificationDAO.markAsRead(selectedNotif.getNotificationId());

                    // Notify borrower
                    Notification borrowerNotif = new Notification();
                    borrowerNotif.setUserId(loan.getBorrowerId());
                    borrowerNotif.setTitle("Renewal Rejected");
                    borrowerNotif.setMessage("Your loan renewal request was rejected.\nReason: " +
                            reasonResult.get());
                    borrowerNotif.setNotificationType("RENEWAL_REJECTED");
                    notificationDAO.createNotification(borrowerNotif);

                    showAlert(Alert.AlertType.INFORMATION, "Rejected", "Renewal request rejected");
                    loadRenewalRequests();
                }
            }
        }
    }

    private int extractLoanIdFromMessage(String message) {
        try {
            String[] parts = message.split("Loan ID:");
            if (parts.length > 1) {
                String idPart = parts[1].split("\n")[0].trim();
                return Integer.parseInt(idPart);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void checkUrgentNotifications() {
        if (currentUser != null) {
            NotificationDAO notificationDAO = new NotificationDAO();
            List<Notification> unreadNotifications = notificationDAO.getUnreadNotifications(currentUser.getUserId());

            if (!unreadNotifications.isEmpty()) {
                showUrgentNotifications(unreadNotifications, notificationDAO);
            }
        }
    }

    private void showUrgentNotifications(List<Notification> notifications, NotificationDAO notificationDAO) {
        for (Notification notif : notifications) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("📬 New Notification");
            alert.setHeaderText(notif.getTitle());
            alert.setContentText(notif.getMessage());

            // Mark as read after showing
            alert.setOnCloseRequest(e -> {
                notificationDAO.markAsRead(notif.getNotificationId());
            });

            alert.showAndWait();
        }
    }



}