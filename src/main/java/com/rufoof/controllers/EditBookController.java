package com.rufoof.controllers;

import com.rufoof.dao.BookDAO;
import com.rufoof.models.Book;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class EditBookController {

    @FXML
    private TextField isbnField;

    @FXML
    private TextField titleField;

    @FXML
    private TextField authorField;

    @FXML
    private TextField publisherField;

    @FXML
    private TextField yearField;

    @FXML
    private TextField genreField;

    @FXML
    private TextField languageField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private ComboBox<String> conditionComboBox;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private BookDAO bookDAO;
    private Book book;

    @FXML
    public void initialize() {
        bookDAO = new BookDAO();

        // Initialize condition combo box
        conditionComboBox.getItems().addAll("NEW", "GOOD", "FAIR", "POOR");
    }

    public void setBook(Book book) {
        this.book = book;

        // Populate fields with book data
        if (book != null) {
            isbnField.setText(book.getIsbn() != null ? book.getIsbn() : "");
            titleField.setText(book.getTitle());
            authorField.setText(book.getAuthor());
            publisherField.setText(book.getPublisher() != null ? book.getPublisher() : "");
            yearField.setText(book.getPublicationYear() > 0 ? String.valueOf(book.getPublicationYear()) : "");
            genreField.setText(book.getGenre() != null ? book.getGenre() : "");
            languageField.setText(book.getLanguage() != null ? book.getLanguage() : "");
            descriptionArea.setText(book.getDescription() != null ? book.getDescription() : "");

            if (book.getCondition() != null) {
                conditionComboBox.setValue(book.getCondition().name());
            } else {
                conditionComboBox.setValue("GOOD");
            }
        }
    }

    @FXML
    private void handleSave(ActionEvent event) {
        // Validation
        if (titleField.getText().trim().isEmpty() || authorField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Title and Author are required fields!");
            return;
        }

        try {
            // Update book object
            book.setIsbn(isbnField.getText().trim());
            book.setTitle(titleField.getText().trim());
            book.setAuthor(authorField.getText().trim());
            book.setPublisher(publisherField.getText().trim());

            if (!yearField.getText().trim().isEmpty()) {
                book.setPublicationYear(Integer.parseInt(yearField.getText().trim()));
            }

            book.setGenre(genreField.getText().trim());
            book.setLanguage(languageField.getText().trim());
            book.setDescription(descriptionArea.getText().trim());
            book.setCondition(Book.BookCondition.valueOf(conditionComboBox.getValue()));

            // Update in database
            if (bookDAO.updateBook(book)) {
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Book updated successfully!");
                closeWindow();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update book");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Publication year must be a valid number");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}