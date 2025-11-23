package com.rufoof.dao;

import com.rufoof.models.Suggestion;
import com.rufoof.utils.DatabaseConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SuggestionDAO {

    // Create new suggestion
    public boolean createSuggestion(Suggestion suggestion) {
        String sql = """
            INSERT INTO Suggestions (user_id, title, description, status)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, suggestion.getUserId());
            pstmt.setString(2, suggestion.getTitle());
            pstmt.setString(3, suggestion.getDescription());
            pstmt.setString(4, suggestion.getStatus().name());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                String getIdSql = "SELECT last_insert_rowid()";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(getIdSql)) {
                    if (rs.next()) {
                        suggestion.setSuggestionId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating suggestion: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Get all suggestions
    public List<Suggestion> getAllSuggestions() {
        List<Suggestion> suggestions = new ArrayList<>();
        String sql = "SELECT * FROM Suggestions ORDER BY submitted_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                suggestions.add(extractSuggestionFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all suggestions: " + e.getMessage());
            e.printStackTrace();
        }
        return suggestions;
    }

    // Get suggestions by user
    public List<Suggestion> getSuggestionsByUser(int userId) {
        List<Suggestion> suggestions = new ArrayList<>();
        String sql = "SELECT * FROM Suggestions WHERE user_id = ? ORDER BY submitted_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                suggestions.add(extractSuggestionFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting suggestions by user: " + e.getMessage());
            e.printStackTrace();
        }
        return suggestions;
    }

    // Update suggestion status
    public boolean updateSuggestionStatus(int suggestionId, Suggestion.SuggestionStatus status) {
        String sql = "UPDATE Suggestions SET status = ? WHERE suggestion_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            pstmt.setInt(2, suggestionId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating suggestion status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Helper method
    private Suggestion extractSuggestionFromResultSet(ResultSet rs) throws SQLException {
        Suggestion suggestion = new Suggestion();
        suggestion.setSuggestionId(rs.getInt("suggestion_id"));
        suggestion.setUserId(rs.getInt("user_id"));
        suggestion.setTitle(rs.getString("title"));
        suggestion.setDescription(rs.getString("description"));
        suggestion.setStatus(Suggestion.SuggestionStatus.valueOf(rs.getString("status")));

        String submittedDate = rs.getString("submitted_date");
        if (submittedDate != null && !submittedDate.isEmpty()) {
            suggestion.setSubmittedDate(LocalDateTime.parse(submittedDate.replace(" ", "T")));
        }

        return suggestion;
    }
}