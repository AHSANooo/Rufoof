package com.rufoof.dao;

import com.rufoof.models.Fine;
import com.rufoof.utils.DatabaseConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FineDAO {

    // Create new fine
    public boolean createFine(Fine fine) {
        String sql = """
            INSERT INTO Fines (loan_id, user_id, amount, reason, due_date, status)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, fine.getLoanId());
            pstmt.setInt(2, fine.getUserId());
            pstmt.setDouble(3, fine.getAmount());
            pstmt.setString(4, fine.getReason());
            pstmt.setString(5, fine.getDueDate() != null ? fine.getDueDate().toString() : null);
            pstmt.setString(6, fine.getStatus().name());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                String getIdSql = "SELECT last_insert_rowid()";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(getIdSql)) {
                    if (rs.next()) {
                        fine.setFineId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating fine: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Get fine by ID
    public Fine getFineById(int fineId) {
        String sql = "SELECT * FROM Fines WHERE fine_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, fineId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractFineFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting fine by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Get fine by loan ID
    public Fine getFineByLoan(int loanId) {
        String sql = "SELECT * FROM Fines WHERE loan_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, loanId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractFineFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting fine by loan: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Get fines by user
    public List<Fine> getFinesByUser(int userId) {
        List<Fine> fines = new ArrayList<>();
        String sql = "SELECT * FROM Fines WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                fines.add(extractFineFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting fines by user: " + e.getMessage());
            e.printStackTrace();
        }
        return fines;
    }

    // Get unpaid fines by user
    public List<Fine> getUnpaidFinesByUser(int userId) {
        List<Fine> fines = new ArrayList<>();
        String sql = "SELECT * FROM Fines WHERE user_id = ? AND status = 'UNPAID'";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                fines.add(extractFineFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting unpaid fines: " + e.getMessage());
            e.printStackTrace();
        }
        return fines;
    }

    // Update fine status
    public boolean updateFineStatus(int fineId, Fine.FineStatus status) {
        String sql = "UPDATE Fines SET status = ?, payment_date = ? WHERE fine_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            if (status == Fine.FineStatus.PAID) {
                pstmt.setString(2, LocalDateTime.now().toString());
            } else {
                pstmt.setString(2, null);
            }
            pstmt.setInt(3, fineId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating fine status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Update fine
    public boolean updateFine(Fine fine) {
        String sql = """
            UPDATE Fines SET amount = ?, reason = ?, due_date = ?, 
            payment_date = ?, status = ? WHERE fine_id = ?
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, fine.getAmount());
            pstmt.setString(2, fine.getReason());
            pstmt.setString(3, fine.getDueDate() != null ? fine.getDueDate().toString() : null);
            pstmt.setString(4, fine.getPaymentDate() != null ? fine.getPaymentDate().toString() : null);
            pstmt.setString(5, fine.getStatus().name());
            pstmt.setInt(6, fine.getFineId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating fine: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Delete fine
    public boolean deleteFine(int fineId) {
        String sql = "DELETE FROM Fines WHERE fine_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, fineId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting fine: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Helper method to extract Fine from ResultSet
    private Fine extractFineFromResultSet(ResultSet rs) throws SQLException {
        Fine fine = new Fine();
        fine.setFineId(rs.getInt("fine_id"));
        fine.setLoanId(rs.getInt("loan_id"));
        fine.setUserId(rs.getInt("user_id"));
        fine.setAmount(rs.getDouble("amount"));
        fine.setReason(rs.getString("reason"));
        fine.setStatus(Fine.FineStatus.valueOf(rs.getString("status")));

        String issueDate = rs.getString("issue_date");
        if (issueDate != null && !issueDate.isEmpty()) {
            fine.setIssueDate(LocalDateTime.parse(issueDate.replace(" ", "T")));
        }

        String dueDate = rs.getString("due_date");
        if (dueDate != null && !dueDate.isEmpty()) {
            fine.setDueDate(LocalDateTime.parse(dueDate.replace(" ", "T")));
        }

        String paymentDate = rs.getString("payment_date");
        if (paymentDate != null && !paymentDate.isEmpty()) {
            fine.setPaymentDate(LocalDateTime.parse(paymentDate.replace(" ", "T")));
        }

        return fine;
    }
}