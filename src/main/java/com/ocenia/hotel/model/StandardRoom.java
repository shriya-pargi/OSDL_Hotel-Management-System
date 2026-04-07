package com.ocenia.hotel.model;

/**
 * Standard Room — basic amenities, no multiplier.
 * Demonstrates: Inheritance, Polymorphism
 */

public class StandardRoom extends Room {
    private static final long serialVersionUID = 1L;

    public StandardRoom(String roomNumber, double basePrice) {
        super(roomNumber, basePrice);
    }

    @Override
    public double calculatePrice(int days) {
        return getBasePrice() * days;
    }

    @Override
    public String getRoomType() { return "Standard"; }
}
