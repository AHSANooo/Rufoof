package com.rufoof.dao;

import com.rufoof.models.Loan;
import com.rufoof.utils.DatabaseConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    // Create new loan
    // Create new loan
    public boolean createLoan(Loan loan) {
        String sql = """
        INSERT INTO Loans (book_id, borrower_id, lender_id, due_date, status)
        VALUES (?, ?, ?, ?, ?)
    """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, loan.getBookId());
            pstmt.setInt(2, loan.getBorrowerId());
            pstmt.setInt(3, loan.getLenderId());
            pstmt.setString(4, loan.getDueDate().toString());
            pstmt.setString(5, loan.getStatus().name());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Get the last inserted ID
                String getIdSql = "SELECT last_insert_rowid()";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(getIdSql)) {
                    if (rs.next()) {
                        loan.setLoanId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating loan: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Get loan by ID
    public Loan getLoanById(int loanId) {
        String sql = "SELECT * FROM Loans WHERE loan_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, loanId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractLoanFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting loan by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Get loans by borrower
    public List<Loan> getLoansByBorrower(int borrowerId) {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM Loans WHERE borrower_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, borrowerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting loans by borrower: " + e.getMessage());
            e.printStackTrace();
        }
        return loans;
    }

    // Get loans by lender
    public List<Loan> getLoansByLender(int lenderId) {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM Loans WHERE lender_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, lenderId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting loans by lender: " + e.getMessage());
            e.printStackTrace();
        }
        return loans;
    }

    // Get loans by book
    public List<Loan> getLoansByBook(int bookId) {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM Loans WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting loans by book: " + e.getMessage());
            e.printStackTrace();
        }
        return loans;
    }

    // Get loans by status
    public List<Loan> getLoansByStatus(Loan.LoanStatus status) {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM Loans WHERE status = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting loans by status: " + e.getMessage());
            e.printStackTrace();
        }
        return loans;
    }

    // Get all active loans (ON_LOAN status)
    public List<Loan> getActiveLoans() {
        return getLoansByStatus(Loan.LoanStatus.ON_LOAN);
    }

    // Get overdue loans
    public List<Loan> getOverdueLoans() {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM Loans WHERE status = 'ON_LOAN' AND due_date < ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, LocalDateTime.now().toString());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting overdue loans: " + e.getMessage());
            e.printStackTrace();
        }
        return loans;
    }

    // Update loan
    public boolean updateLoan(Loan loan) {
        String sql = """
            UPDATE Loans SET book_id = ?, borrower_id = ?, lender_id = ?, 
            loan_date = ?, due_date = ?, return_date = ?, status = ? 
            WHERE loan_id = ?
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, loan.getBookId());
            pstmt.setInt(2, loan.getBorrowerId());
            pstmt.setInt(3, loan.getLenderId());
            pstmt.setString(4, loan.getLoanDate().toString());
            pstmt.setString(5, loan.getDueDate().toString());
            pstmt.setString(6, loan.getReturnDate() != null ? loan.getReturnDate().toString() : null);
            pstmt.setString(7, loan.getStatus().name());
            pstmt.setInt(8, loan.getLoanId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating loan: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Update loan status
    public boolean updateLoanStatus(int loanId, Loan.LoanStatus status) {
        String sql = "UPDATE Loans SET status = ? WHERE loan_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            pstmt.setInt(2, loanId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating loan status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Return book (update return date and status)
    public boolean returnBook(int loanId) {
        String sql = "UPDATE Loans SET return_date = ?, status = 'RETURNED' WHERE loan_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, LocalDateTime.now().toString());
            pstmt.setInt(2, loanId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error returning book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Delete loan
    public boolean deleteLoan(int loanId) {
        String sql = "DELETE FROM Loans WHERE loan_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, loanId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting loan: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Helper method to extract Loan from ResultSet
    private Loan extractLoanFromResultSet(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setLoanId(rs.getInt("loan_id"));
        loan.setBookId(rs.getInt("book_id"));
        loan.setBorrowerId(rs.getInt("borrower_id"));
        loan.setLenderId(rs.getInt("lender_id"));

        String loanDate = rs.getString("loan_date");
        if (loanDate != null) {
            loan.setLoanDate(LocalDateTime.parse(loanDate.replace(" ", "T")));
        }

        String dueDate = rs.getString("due_date");
        if (dueDate != null) {
            loan.setDueDate(LocalDateTime.parse(dueDate.replace(" ", "T")));
        }

        String returnDate = rs.getString("return_date");
        if (returnDate != null) {
            loan.setReturnDate(LocalDateTime.parse(returnDate.replace(" ", "T")));
        }

        loan.setStatus(Loan.LoanStatus.valueOf(rs.getString("status")));

        return loan;
    }
}