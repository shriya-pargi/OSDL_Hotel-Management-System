package com.ocenia.hotel.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bookingId;
    private String customerId;
    private String roomNumber;
    private LocalDate bookingDate;
    private BookingStatus status;

    public enum BookingStatus {
        PENDING, ACTIVE, CHECKED_OUT, CANCELLED
    }

    public Booking(String bookingId, String customerId, String roomNumber, LocalDate bookingDate) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.roomNumber = roomNumber;
        this.bookingDate = bookingDate;
        this.status = BookingStatus.ACTIVE;
    }

    public String getBookingId() { return bookingId; }
    public String getCustomerId() { return customerId; }
    public String getRoomNumber() { return roomNumber; }
    public LocalDate getBookingDate() { return bookingDate; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
}
