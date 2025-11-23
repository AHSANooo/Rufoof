package com.rufoof.controllers;

import com.rufoof.dao.BookDAO;
import com.rufoof.dao.NotificationDAO;
import com.rufoof.models.Notification;
import com.rufoof.dao.RatingDAO;
import com.rufoof.dao.FineDAO;
import com.rufoof.models.Fine;
import com.rufoof.dao.LoanDAO;
import com.rufoof.dao.UserDAO;
import com.rufoof.models.Book;
import com.rufoof.models.Fine;
import com.rufoof.models.Loan;
import com.rufoof.models.User;
import com.rufoof.services.AuthService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import com.rufoof.dao.FineDAO;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class BorrowerDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label activeLoanLabel;

    @FXML
    private Label pendingRequestLabel;

    @FXML
    private Label returnedBooksLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> searchTypeComboBox;

    @FXML
    private TableView<Book> availableBooksTable;

    @FXML
    private TableColumn<Book, Integer> bookIdColumn;

    @FXML
    private TableColumn<Book, String> titleColumn;

    @FXML
    private TableColumn<Book, String> authorColumn;

    @FXML
    private TableColumn<Book, String> genreColumn;

    @FXML
    private TableColumn<Book, String> ownerColumn;

    @FXML
    private TableView<Loan> myLoansTable;

    @FXML
    private TableColumn<Loan, Integer> loanIdColumn;

    @FXML
    private TableColumn<Loan, String> loanBookTitleColumn;

    @FXML
    private TableColumn<Loan, String> loanDateColumn;

    @FXML
    private TableView<Fine> myFinesTable;

    @FXML
    private TableColumn<Fine, Integer> myFineIdColumn;

    @FXML
    private TableColumn<Fine, String> myFineBookColumn;

    @FXML
    private TableColumn<Fine, Double> myFineAmountColumn;

    @FXML
    private TableColumn<Fine, String> myFineReasonColumn;

    @FXML
    private TableColumn<Fine, String> myFineStatusColumn;

    @FXML
    private Button viewFineDetailsButton;

    private FineDAO fineDAO;



    @FXML
    private TableColumn<Loan, String> dueDateColumn;

    @FXML
    private TableColumn<Loan, String> statusColumn;

    @FXML
    private Button requestLoanButton;

    @FXML
    private Button viewBookDetailsButton;

    @FXML
    private Button returnBookButton;

    @FXML
    private Button logoutButton;

    private BookDAO bookDAO;
    private LoanDAO loanDAO;
    private UserDAO userDAO;
    private RatingDAO ratingDAO;
    private User currentUser;

    @FXML
    public void initialize() {
        bookDAO = new BookDAO();
        loanDAO = new LoanDAO();
        ratingDAO = new RatingDAO();
        fineDAO = new FineDAO();
        userDAO = new UserDAO();
        currentUser = AuthService.getCurrentUser();
        // Check for urgent notifications on dashboard load
        checkUrgentNotifications();

        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getFullName());
        }

        // Initialize search type combo box
        searchTypeComboBox.getItems().addAll("All", "Title", "Author", "Genre");
        searchTypeComboBox.setValue("All");

        // Initialize Available Books table columns
        bookIdColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getBookId()).asObject());

        titleColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTitle()));

        authorColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAuthor()));

        genreColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getGenre()));

        ownerColumn.setCellValueFactory(cellData -> {
            int ownerId = cellData.getValue().getOwnerId();
            User owner = userDAO.getUserById(ownerId);
            return new javafx.beans.property.SimpleStringProperty(
                    owner != null ? owner.getUsername() : "Unknown");
        });

        // Initialize My Fines table columns
        myFineIdColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getFineId()).asObject());

        myFineBookColumn.setCellValueFactory(cellData -> {
            int loanId = cellData.getValue().getLoanId();
            Loan loan = loanDAO.getLoanById(loanId);
            if (loan != null) {
                Book book = bookDAO.getBookById(loan.getBookId());
                return new javafx.beans.property.SimpleStringProperty(book != null ? book.getTitle() : "N/A");
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });

        myFineAmountColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getAmount()).asObject());

        myFineReasonColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getReason()));

        myFineStatusColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus().name()));

// Load fines
        loadMyFines();



        // Initialize My Loans table columns
        loanIdColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getLoanId()).asObject());

        loanBookTitleColumn.setCellValueFactory(cellData -> {
            int bookId = cellData.getValue().getBookId();
            Book book = bookDAO.getBookById(bookId);
            return new javafx.beans.property.SimpleStringProperty(book != null ? book.getTitle() : "N/A");
        });

        loanDateColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getLoanDate() != null ?
                                cellData.getValue().getLoanDate().toLocalDate().toString() : "N/A"));

        dueDateColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getDueDate() != null ?
                                cellData.getValue().getDueDate().toLocalDate().toString() : "N/A"));

        statusColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus().name()));

        // Add search listener
        searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());

        myLoansTable.setRowFactory(tv -> new TableRow<Loan>() {
            @Override
            protected void updateItem(Loan loan, boolean empty) {
                super.updateItem(loan, empty);
                if (loan == null || empty) {
                    setStyle("");
                } else if (loan.isOverdue()) {
                    setStyle("-fx-background-color: #ffcccc;"); // Light red for overdue
                } else {
                    setStyle("");
                }
            }
        });



        // Load data
        loadAvailableBooks();
        loadMyLoans();
        updateStatistics();

    }

    private void loadAvailableBooks() {
        List<Book> books = bookDAO.getBooksByStatus(Book.BookStatus.AVAILABLE);
        ObservableList<Book> booksList = FXCollections.observableArrayList(books);
        availableBooksTable.setItems(booksList);
    }

    private void loadMyLoans() {
        if (currentUser != null) {
            List<Loan> loans = loanDAO.getLoansByBorrower(currentUser.getUserId());
            ObservableList<Loan> loansList = FXCollections.observableArrayList(loans);
            myLoansTable.setItems(loansList);
        }
    }

    private void updateStatistics() {
        if (currentUser != null) {
            List<Loan> allLoans = loanDAO.getLoansByBorrower(currentUser.getUserId());

            long active = allLoans.stream()
                    .filter(l -> l.getStatus() == Loan.LoanStatus.ON_LOAN)
                    .count();

            long pending = allLoans.stream()
                    .filter(l -> l.getStatus() == Loan.LoanStatus.PENDING)
                    .count();

            long returned = allLoans.stream()
                    .filter(l -> l.getStatus() == Loan.LoanStatus.RETURNED)
                    .count();

            activeLoanLabel.setText(String.valueOf(active));
            pendingRequestLabel.setText(String.valueOf(pending));
            returnedBooksLabel.setText(String.valueOf(returned));
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase().trim();
        String searchType = searchTypeComboBox.getValue();

        if (searchText.isEmpty()) {
            loadAvailableBooks();
            return;
        }

        List<Book> allBooks = bookDAO.getBooksByStatus(Book.BookStatus.AVAILABLE);
        ObservableList<Book> filteredBooks = FXCollections.observableArrayList();

        for (Book book : allBooks) {
            boolean matches = false;

            switch (searchType) {
                case "Title":
                    matches = book.getTitle().toLowerCase().contains(searchText);
                    break;
                case "Author":
                    matches = book.getAuthor().toLowerCase().contains(searchText);
                    break;
                case "Genre":
                    matches = book.getGenre() != null &&
                            book.getGenre().toLowerCase().contains(searchText);
                    break;
                case "All":
                default:
                    matches = book.getTitle().toLowerCase().contains(searchText) ||
                            book.getAuthor().toLowerCase().contains(searchText) ||
                            (book.getGenre() != null && book.getGenre().toLowerCase().contains(searchText));
                    break;
            }

            if (matches) {
                filteredBooks.add(book);
            }
        }

        availableBooksTable.setItems(filteredBooks);
    }

    @FXML
    private void handleRequestLoan(ActionEvent event) {
        Book selectedBook = availableBooksTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a book to request");
            return;
        }

        // Create loan request dialog
        TextInputDialog dialog = new TextInputDialog("14");
        dialog.setTitle("Request Book Loan");
        dialog.setHeaderText("Request: " + selectedBook.getTitle());
        dialog.setContentText("How many days do you need this book?");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                int days = Integer.parseInt(result.get());

                if (days < 1 || days > 90) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input",
                            "Loan period must be between 1 and 90 days");
                    return;
                }

                // Create loan request
                Loan newLoan = new Loan();
                newLoan.setBookId(selectedBook.getBookId());
                newLoan.setBorrowerId(currentUser.getUserId());
                newLoan.setLenderId(selectedBook.getOwnerId());
                newLoan.setLoanDate(LocalDateTime.now());
                newLoan.setDueDate(LocalDateTime.now().plusDays(days));
                newLoan.setStatus(Loan.LoanStatus.PENDING);

                if (loanDAO.createLoan(newLoan)) {
                    showAlert(Alert.AlertType.INFORMATION, "Success",
                            "Loan request sent successfully!\n" +
                                    "Please wait for lender approval.");

                    loadMyLoans();
                    updateStatistics();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to create loan request");
                }

            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Invalid Input",
                        "Please enter a valid number of days");
            }
        }
    }

    @FXML
    private void handleViewBookDetails(ActionEvent event) {
        Book selectedBook = availableBooksTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a book to view details");
            return;
        }

        User owner = userDAO.getUserById(selectedBook.getOwnerId());

        String details = String.format(
                "Book Details\n\n" +
                        "Title: %s\n" +
                        "Author: %s\n" +
                        "ISBN: %s\n" +
                        "Publisher: %s\n" +
                        "Publication Year: %d\n" +
                        "Genre: %s\n" +
                        "Language: %s\n" +
                        "Condition: %s\n" +
                        "Owner: %s\n\n" +
                        "Description:\n%s",
                selectedBook.getTitle(),
                selectedBook.getAuthor(),
                selectedBook.getIsbn() != null ? selectedBook.getIsbn() : "N/A",
                selectedBook.getPublisher() != null ? selectedBook.getPublisher() : "N/A",
                selectedBook.getPublicationYear(),
                selectedBook.getGenre() != null ? selectedBook.getGenre() : "N/A",
                selectedBook.getLanguage() != null ? selectedBook.getLanguage() : "N/A",
                selectedBook.getCondition() != null ? selectedBook.getCondition().name() : "N/A",
                owner != null ? owner.getFullName() + " (@" + owner.getUsername() + ")" : "Unknown",
                selectedBook.getDescription() != null ? selectedBook.getDescription() : "No description available"
        );

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Book Details");
        alert.setHeaderText(selectedBook.getTitle());
        alert.setContentText(details);

        // Make dialog resizable for long descriptions
        alert.setResizable(true);
        alert.getDialogPane().setPrefWidth(500);

        alert.showAndWait();
    }

    @FXML
    private void handleReturnBook(ActionEvent event) {
        Loan selectedLoan = myLoansTable.getSelectionModel().getSelectedItem();
        if (selectedLoan == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a loan to return");
            return;
        }

        if (selectedLoan.getStatus() != Loan.LoanStatus.ON_LOAN) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action",
                    "Only active loans can be returned");
            return;
        }

        // Check if overdue
        if (selectedLoan.isOverdue()) {
            handleOverdueReturn(selectedLoan);
        } else {
            handleNormalReturn(selectedLoan);
        }
    }

    private void handleNormalReturn(Loan loan) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Return Book");
        confirmation.setHeaderText("Confirm Book Return");
        confirmation.setContentText("Have you returned this book to the lender?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (loanDAO.returnBook(loan.getLoanId())) {
                bookDAO.updateBookStatus(loan.getBookId(), Book.BookStatus.AVAILABLE);

                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Book marked as returned!\nPlease rate your experience.");

                openRatingDialog(loan);

                loadMyLoans();
                loadAvailableBooks();
                updateStatistics();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to mark book as returned");
            }
        }
    }

    private void handleOverdueReturn(Loan loan) {
        long daysOverdue = loan.getDaysOverdue();
        double fineAmount = loan.calculateFine();

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Overdue Book - Fine Required");
        alert.setHeaderText("This book is overdue!");
        alert.setContentText(String.format(
                "Days Overdue: %d\n" +
                        "Fine Amount: Rs. %.2f (Rs. 100 per day)\n\n" +
                        "You must pay the fine before returning the book.\n" +
                        "Have you paid the fine to the lender?",
                daysOverdue, fineAmount
        ));

        ButtonType payButton = new ButtonType("Mark Fine as Paid");
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(payButton, cancelButton);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == payButton) {
            // Create fine record
            Fine fine = new Fine();
            fine.setLoanId(loan.getLoanId());
            fine.setUserId(currentUser.getUserId());
            fine.setAmount(fineAmount);
            fine.setReason("Overdue return - " + daysOverdue + " days late");
            fine.setDueDate(LocalDateTime.now().plusDays(7)); // 7 days to confirm payment
            fine.setStatus(Fine.FineStatus.UNPAID);

            FineDAO fineDAO = new FineDAO();
            if (fineDAO.createFine(fine)) {
                // Update loan status to indicate pending fine confirmation
                loan.setStatus(Loan.LoanStatus.RETURNED);
                loan.setReturnDate(LocalDateTime.now());
                loanDAO.updateLoan(loan);

                showAlert(Alert.AlertType.INFORMATION, "Fine Payment Pending",
                        "Fine marked as paid by you.\n" +
                                "Waiting for lender to confirm payment.\n\n" +
                                "Book will be returned after lender confirms the fine payment.");

                loadMyLoans();
                updateStatistics();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to process fine");
            }
        }
    }

    private void openRatingDialog(Loan loan) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/rate_experience.fxml"));
            Parent root = loader.load();

            RateExperienceController controller = loader.getController();
            controller.setLoan(loan);

            Stage stage = new Stage();
            stage.setTitle("Rate Your Experience");
            stage.setScene(new Scene(root, 500, 400));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not open rating dialog");
        }
    }

    @FXML
    private void handleCancelRequest(ActionEvent event) {
        Loan selectedLoan = myLoansTable.getSelectionModel().getSelectedItem();
        if (selectedLoan == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a request to cancel");
            return;
        }

        if (selectedLoan.getStatus() != Loan.LoanStatus.PENDING) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action",
                    "Only pending requests can be cancelled");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Cancel Request");
        confirmation.setHeaderText("Cancel Loan Request");
        confirmation.setContentText("Are you sure you want to cancel this loan request?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (loanDAO.deleteLoan(selectedLoan.getLoanId())) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Loan request cancelled");
                loadMyLoans();
                updateStatistics();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to cancel request");
            }
        }
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadAvailableBooks();
        loadMyLoans();
        loadMyFines();
        updateStatistics();
        showAlert(Alert.AlertType.INFORMATION, "Refreshed", "Data refreshed successfully");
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
    @FXML
    private void handleViewLoanHistory(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/loan_history.fxml"));
            Parent root = loader.load();

            LoanHistoryController controller = loader.getController();
            controller.setViewType("borrower");

            Stage stage = new Stage();
            stage.setTitle("My Borrowing History");
            stage.setScene(new Scene(root, 900, 600));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open loan history");
        }
    }

    private void loadMyFines() {
        if (currentUser != null) {
            List<Fine> fines = fineDAO.getFinesByUser(currentUser.getUserId());
            ObservableList<Fine> finesList = FXCollections.observableArrayList(fines);
            myFinesTable.setItems(finesList);
        }
    }

    @FXML
    private void handleViewFineDetails(ActionEvent event) {
        Fine selectedFine = myFinesTable.getSelectionModel().getSelectedItem();
        if (selectedFine == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a fine to view details");
            return;
        }

        Loan loan = loanDAO.getLoanById(selectedFine.getLoanId());
        Book book = loan != null ? bookDAO.getBookById(loan.getBookId()) : null;

        String statusInfo = "";
        switch (selectedFine.getStatus()) {
            case UNPAID:
                statusInfo = "Status: Waiting for lender to confirm your payment";
                break;
            case PAID:
                statusInfo = "Status: Payment confirmed by lender on " +
                        (selectedFine.getPaymentDate() != null ?
                                selectedFine.getPaymentDate().toLocalDate().toString() : "N/A");
                break;
            case WAIVED:
                statusInfo = "Status: Fine waived by lender";
                break;
        }

        String details = String.format(
                "Fine Details\n\n" +
                        "Fine ID: %d\n" +
                        "Book: %s\n" +
                        "Amount: Rs. %.2f\n" +
                        "Reason: %s\n" +
                        "Issue Date: %s\n" +
                        "%s\n",
                selectedFine.getFineId(),
                book != null ? book.getTitle() : "N/A",
                selectedFine.getAmount(),
                selectedFine.getReason(),
                selectedFine.getIssueDate() != null ? selectedFine.getIssueDate().toLocalDate().toString() : "N/A",
                statusInfo
        );

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Fine Details");
        alert.setHeaderText("Fine #" + selectedFine.getFineId());
        alert.setContentText(details);
        alert.showAndWait();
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

    @FXML
    private void handleRenewLoan(ActionEvent event) {
        Loan selectedLoan = myLoansTable.getSelectionModel().getSelectedItem();
        if (selectedLoan == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a loan to renew");
            return;
        }

        if (selectedLoan.getStatus() != Loan.LoanStatus.ON_LOAN) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action",
                    "Only active loans can be renewed");
            return;
        }

        // Check if already overdue
        if (selectedLoan.isOverdue()) {
            showAlert(Alert.AlertType.ERROR, "Cannot Renew",
                    "Cannot renew an overdue loan. Please return the book and pay any fines.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Renew Loan");
        confirmation.setHeaderText("Request Loan Extension");
        confirmation.setContentText("Request 5 more days for this book?\n" +
                "Current Due Date: " + selectedLoan.getDueDate().toLocalDate() + "\n" +
                "New Due Date: " + selectedLoan.getDueDate().plusDays(5).toLocalDate());

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Create notification for lender
            NotificationDAO notificationDAO = new NotificationDAO();
            Book book = bookDAO.getBookById(selectedLoan.getBookId());

            Notification notification = new Notification();
            notification.setUserId(selectedLoan.getLenderId());
            notification.setTitle("Loan Renewal Request");
            notification.setMessage("Borrower " + currentUser.getFullName() +
                    " requests to renew loan for: " + (book != null ? book.getTitle() : "Book") +
                    "\nLoan ID: " + selectedLoan.getLoanId() +
                    "\nRequested Extension: 5 days");
            notification.setNotificationType("RENEWAL_REQUEST");

            if (notificationDAO.createNotification(notification)) {
                showAlert(Alert.AlertType.INFORMATION, "Request Sent",
                        "Renewal request sent to lender.\nWaiting for approval.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to send renewal request");
            }
        }
    }


    private void checkUrgentNotifications() {
        if (currentUser != null) {
            NotificationDAO notificationDAO = new NotificationDAO();
            List<Notification> unreadNotifications = notificationDAO.getUnreadNotifications(currentUser.getUserId());

            // Filter urgent notifications (demand back, renewal rejected, etc.)
            List<Notification> urgentNotifs = unreadNotifications.stream()
                    .filter(n -> "DEMAND_BACK".equals(n.getNotificationType()) ||
                            "RENEWAL_REJECTED".equals(n.getNotificationType()) ||
                            "RENEWAL_APPROVED".equals(n.getNotificationType()))
                    .toList();

            if (!urgentNotifs.isEmpty()) {
                showUrgentNotifications(urgentNotifs, notificationDAO);
            }
        }
    }

    private void showUrgentNotifications(List<Notification> notifications, NotificationDAO notificationDAO) {
        for (Notification notif : notifications) {
            Alert alert;

            if ("DEMAND_BACK".equals(notif.getNotificationType())) {
                alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("⚠️ URGENT NOTIFICATION");
            } else {
                alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("📬 New Notification");
            }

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