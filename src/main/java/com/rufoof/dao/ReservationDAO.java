package com.rufoof.dao;

import com.rufoof.models.Reservation;
import com.rufoof.utils.DatabaseConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    // Create new reservation
    // Create new reservation
    public boolean createReservation(Reservation reservation) {
        String sql = """
        INSERT INTO Reservations (book_id, user_id, queue_position, status)
        VALUES (?, ?, ?, ?)
    """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservation.getBookId());
            pstmt.setInt(2, reservation.getUserId());
            pstmt.setInt(3, reservation.getQueuePosition());
            pstmt.setString(4, reservation.getStatus().name());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Get the last inserted ID
                String getIdSql = "SELECT last_insert_rowid()";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(getIdSql)) {
                    if (rs.next()) {
                        reservation.setReservationId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating reservation: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Get reservation by ID
    public Reservation getReservationById(int reservationId) {
        String sql = "SELECT * FROM Reservations WHERE reservation_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservationId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractReservationFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting reservation by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Get reservations by user
    public List<Reservation> getReservationsByUser(int userId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM Reservations WHERE user_id = ? ORDER BY queue_position";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                reservations.add(extractReservationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting reservations by user: " + e.getMessage());
            e.printStackTrace();
        }
        return reservations;
    }

    // Get reservations by book
    public List<Reservation> getReservationsByBook(int bookId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM Reservations WHERE book_id = ? ORDER BY queue_position";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                reservations.add(extractReservationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting reservations by book: " + e.getMessage());
            e.printStackTrace();
        }
        return reservations;
    }

    // Get active reservations for a book
    public List<Reservation> getActiveReservationsByBook(int bookId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM Reservations WHERE book_id = ? AND status = 'ACTIVE' ORDER BY queue_position";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                reservations.add(extractReservationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting active reservations: " + e.getMessage());
            e.printStackTrace();
        }
        return reservations;
    }

    // Get next reservation in queue for a book
    public Reservation getNextReservation(int bookId) {
        String sql = """
            SELECT * FROM Reservations 
            WHERE book_id = ? AND status = 'ACTIVE' 
            ORDER BY queue_position ASC LIMIT 1
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractReservationFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting next reservation: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Update reservation
    public boolean updateReservation(Reservation reservation) {
        String sql = """
            UPDATE Reservations SET book_id = ?, user_id = ?, queue_position = ?, status = ? 
            WHERE reservation_id = ?
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservation.getBookId());
            pstmt.setInt(2, reservation.getUserId());
            pstmt.setInt(3, reservation.getQueuePosition());
            pstmt.setString(4, reservation.getStatus().name());
            pstmt.setInt(5, reservation.getReservationId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reservation: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Update reservation status
    public boolean updateReservationStatus(int reservationId, Reservation.ReservationStatus status) {
        String sql = "UPDATE Reservations SET status = ? WHERE reservation_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            pstmt.setInt(2, reservationId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reservation status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Cancel reservation
    public boolean cancelReservation(int reservationId) {
        return updateReservationStatus(reservationId, Reservation.ReservationStatus.CANCELLED);
    }

    // Delete reservation
    public boolean deleteReservation(int reservationId) {
        String sql = "DELETE FROM Reservations WHERE reservation_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting reservation: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Helper method to extract Reservation from ResultSet
    private Reservation extractReservationFromResultSet(ResultSet rs) throws SQLException {
        Reservation reservation = new Reservation();
        reservation.setReservationId(rs.getInt("reservation_id"));
        reservation.setBookId(rs.getInt("book_id"));
        reservation.setUserId(rs.getInt("user_id"));
        reservation.setQueuePosition(rs.getInt("queue_position"));
        reservation.setStatus(Reservation.ReservationStatus.valueOf(rs.getString("status")));

        String reservationDate = rs.getString("reservation_date");
        if (reservationDate != null) {
            reservation.setReservationDate(LocalDateTime.parse(reservationDate.replace(" ", "T")));
        }

        return reservation;
    }
}