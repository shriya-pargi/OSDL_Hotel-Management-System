package com.ocenia.hotel.model;

public class SuiteRoom extends Room {
    private static final long serialVersionUID = 1L;

    public SuiteRoom(String roomNumber, double basePrice) {
        super(roomNumber, basePrice);
    }

    @Override
    public double calculatePrice(int days) {
        // Suites include complimentary breakfast — 1.25 multiplier
        return getBasePrice() * days * 1.25;
    }

    @Override
    public String getRoomType() { return "Suite"; }
}
