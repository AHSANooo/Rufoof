package com.rufoof.controllers;

import com.rufoof.dao.RatingDAO;
import com.rufoof.dao.UserDAO;
import com.rufoof.models.Loan;
import com.rufoof.models.Rating;
import com.rufoof.services.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RateExperienceController {

    @FXML
    private Label instructionLabel;

    @FXML
    private Slider ratingSlider;

    @FXML
    private Label ratingValueLabel;

    @FXML
    private TextArea feedbackArea;

    @FXML
    private Button submitButton;

    @FXML
    private Button skipButton;

    private RatingDAO ratingDAO;
    private UserDAO userDAO;
    private Loan loan;

    @FXML
    public void initialize() {
        ratingDAO = new RatingDAO();
        userDAO = new UserDAO();

        // Setup slider
        ratingSlider.setMin(1);
        ratingSlider.setMax(5);
        ratingSlider.setValue(5);
        ratingSlider.setShowTickLabels(true);
        ratingSlider.setShowTickMarks(true);
        ratingSlider.setMajorTickUnit(1);
        ratingSlider.setMinorTickCount(0);
        ratingSlider.setSnapToTicks(true);

        // Update label when slider changes
        ratingSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateRatingLabel(newVal.intValue());
        });

        updateRatingLabel(5);
    }

    public void setLoan(Loan loan) {
        this.loan = loan;

        if (loan != null) {
            var lender = userDAO.getUserById(loan.getLenderId());
            if (lender != null) {
                instructionLabel.setText("How was your experience with " + lender.getFullName() + "?");
            }
        }
    }

    private void updateRatingLabel(int rating) {
        String[] labels = {"", "Poor", "Fair", "Good", "Very Good", "Excellent"};
        ratingValueLabel.setText(rating + " - " + labels[rating]);
    }

    @FXML
    private void handleSubmit(ActionEvent event) {
        if (loan == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Loan information not available");
            return;
        }

        int ratingValue = (int) ratingSlider.getValue();
        String feedback = feedbackArea.getText().trim();

        // Create rating
        Rating rating = new Rating();
        rating.setLoanId(loan.getLoanId());
        rating.setRaterId(AuthService.getCurrentUser().getUserId());
        rating.setRatedId(loan.getLenderId());
        rating.setRatingValue(ratingValue);
        rating.setFeedback(feedback.isEmpty() ? null : feedback);

        if (ratingDAO.createRating(rating)) {
            // Update lender's average rating
            double avgRating = ratingDAO.getAverageRatingForUser(loan.getLenderId());
            var lender = userDAO.getUserById(loan.getLenderId());
            if (lender != null) {
                lender.setRating(avgRating);
                userDAO.updateUser(lender);
            }

            showAlert(Alert.AlertType.INFORMATION, "Thank You!",
                    "Your rating has been submitted successfully!");
            closeWindow();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to submit rating");
        }
    }

    @FXML
    private void handleSkip(ActionEvent event) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Skip Rating");
        confirmation.setHeaderText("Skip Rating?");
        confirmation.setContentText("Are you sure you want to skip rating this experience?");


    }

    private void closeWindow() {
        Stage stage = (Stage) submitButton.getScene().getWindow();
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