package com.rufoof.dao;

import com.rufoof.models.Rating;
import com.rufoof.utils.DatabaseConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RatingDAO {

    // Create new rating
    public boolean createRating(Rating rating) {
        String sql = """
            INSERT INTO Ratings (loan_id, rater_id, rated_id, rating_value, feedback)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, rating.getLoanId());
            pstmt.setInt(2, rating.getRaterId());
            pstmt.setInt(3, rating.getRatedId());
            pstmt.setInt(4, rating.getRatingValue());
            pstmt.setString(5, rating.getFeedback());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Get the last inserted ID
                String getIdSql = "SELECT last_insert_rowid()";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(getIdSql)) {
                    if (rs.next()) {
                        rating.setRatingId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating rating: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Get rating by ID
    public Rating getRatingById(int ratingId) {
        String sql = "SELECT * FROM Ratings WHERE rating_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, ratingId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractRatingFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting rating by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Get ratings for a specific user (ratings they received)
    public List<Rating> getRatingsForUser(int userId) {
        List<Rating> ratings = new ArrayList<>();
        String sql = "SELECT * FROM Ratings WHERE rated_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                ratings.add(extractRatingFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting ratings for user: " + e.getMessage());
            e.printStackTrace();
        }
        return ratings;
    }

    // Get ratings by a specific user (ratings they gave)
    public List<Rating> getRatingsByUser(int userId) {
        List<Rating> ratings = new ArrayList<>();
        String sql = "SELECT * FROM Ratings WHERE rater_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                ratings.add(extractRatingFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting ratings by user: " + e.getMessage());
            e.printStackTrace();
        }
        return ratings;
    }

    // Get rating for a specific loan
    public Rating getRatingByLoan(int loanId) {
        String sql = "SELECT * FROM Ratings WHERE loan_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, loanId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractRatingFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting rating by loan: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Calculate average rating for a user
    public double getAverageRatingForUser(int userId) {
        String sql = "SELECT AVG(rating_value) as avg_rating FROM Ratings WHERE rated_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("avg_rating");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating average rating: " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }

    // Update rating
    public boolean updateRating(Rating rating) {
        String sql = """
            UPDATE Ratings SET rating_value = ?, feedback = ? WHERE rating_id = ?
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, rating.getRatingValue());
            pstmt.setString(2, rating.getFeedback());
            pstmt.setInt(3, rating.getRatingId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating rating: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Delete rating
    public boolean deleteRating(int ratingId) {
        String sql = "DELETE FROM Ratings WHERE rating_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, ratingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting rating: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Helper method to extract Rating from ResultSet
    private Rating extractRatingFromResultSet(ResultSet rs) throws SQLException {
        Rating rating = new Rating();
        rating.setRatingId(rs.getInt("rating_id"));
        rating.setLoanId(rs.getInt("loan_id"));
        rating.setRaterId(rs.getInt("rater_id"));
        rating.setRatedId(rs.getInt("rated_id"));
        rating.setRatingValue(rs.getInt("rating_value"));
        rating.setFeedback(rs.getString("feedback"));

        String ratingDate = rs.getString("rating_date");
        if (ratingDate != null && !ratingDate.isEmpty()) {
            rating.setRatingDate(LocalDateTime.parse(ratingDate.replace(" ", "T")));
        }

        return rating;
    }
}