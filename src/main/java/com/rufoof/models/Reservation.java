package com.rufoof.models;

import java.time.LocalDateTime;

public class Reservation {
    private int reservationId;
    private int bookId;
    private int userId;
    private LocalDateTime reservationDate;
    private int queuePosition;
    private ReservationStatus status;

    // Enum
    public enum ReservationStatus {
        ACTIVE, FULFILLED, CANCELLED
    }

    // Constructors
    public Reservation() {
        this.reservationDate = LocalDateTime.now();
        this.status = ReservationStatus.ACTIVE;
    }

    public Reservation(int bookId, int userId, int queuePosition) {
        this();
        this.bookId = bookId;
        this.userId = userId;
        this.queuePosition = queuePosition;
    }

    // Getters and Setters
    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDateTime getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDateTime reservationDate) {
        this.reservationDate = reservationDate;
    }

    public int getQueuePosition() {
        return queuePosition;
    }

    public void setQueuePosition(int queuePosition) {
        this.queuePosition = queuePosition;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "reservationId=" + reservationId +
                ", bookId=" + bookId +
                ", userId=" + userId +
                ", queuePosition=" + queuePosition +
                ", status=" + status +
                '}';
    }
}