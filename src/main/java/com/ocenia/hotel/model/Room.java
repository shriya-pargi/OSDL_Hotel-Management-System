package com.ocenia.hotel.model;

import java.io.Serializable;

/**
 * Abstract base class for all room types.
 * Demonstrates: Abstraction, Encapsulation
 */
public abstract class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private String roomNumber;
    private double basePrice;
    private RoomStatus status;
    private String currentCustomerId; // null if available

    public enum RoomStatus {
        AVAILABLE, OCCUPIED, DIRTY, CLEANING, COMPLAINT
    }

    public Room(String roomNumber, double basePrice) {
        if (roomNumber == null || !roomNumber.matches("\\d+")) {
            throw new IllegalArgumentException("Room number must contain only digits.");
        }
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Room number must not be empty.");
        }
        if ("0".equals(roomNumber.trim())) {
            throw new IllegalArgumentException("Room number must not be '0'.");
        }
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Base price must be greater than 0.");
        }
        this.roomNumber = roomNumber.trim();
        this.basePrice = basePrice;
        this.status = RoomStatus.AVAILABLE;
    }

    // Abstract method — polymorphic price calculation
    public abstract double calculatePrice(int days);

    public abstract String getRoomType();

    // Getters & Setters
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }

    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }

    public String getCurrentCustomerId() { return currentCustomerId; }
    public void setCurrentCustomerId(String currentCustomerId) { this.currentCustomerId = currentCustomerId; }

    public boolean isAvailable() {
        return status == RoomStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return String.format("Room %s [%s] - ₹%.2f/night - %s",
                roomNumber, getRoomType(), basePrice, status);
    }
}
