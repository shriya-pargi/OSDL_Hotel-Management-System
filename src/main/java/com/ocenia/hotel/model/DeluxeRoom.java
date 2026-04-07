package com.ocenia.hotel.model;

public class DeluxeRoom extends Room {
    private static final long serialVersionUID = 1L;

    public DeluxeRoom(String roomNumber, double basePrice) {
        super(roomNumber, basePrice);
    }

    @Override
    public double calculatePrice(int days) {
        // 10% weekend surcharge — simplified as flat 1.10 multiplier
        return getBasePrice() * days * 1.10;
    }

    @Override
    public String getRoomType() { return "Deluxe"; }
}
