package com.ocenia.hotel.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    private String billId;
    private Customer customer;
    private Room room;
    private double roomCharges;
    private double serviceCharges;
    private double totalAmount;
    private LocalDateTime generatedAt;

    public Bill(String billId, Customer customer, Room room) {
        this.billId = billId;
        this.customer = customer;
        this.room = room;
        this.generatedAt = LocalDateTime.now();
        this.roomCharges = room.calculatePrice(customer.getStayDuration());
        this.serviceCharges = customer.getServiceTotal();
        this.totalAmount = roomCharges + serviceCharges;
    }

    public String formatBill() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("       OCENIA HOTEL MANAGEMENT\n");
        sb.append("========================================\n");
        sb.append("Bill ID     : ").append(billId).append("\n");
        sb.append("Date        : ").append(generatedAt.format(dtf)).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("Guest Name  : ").append(customer.getName()).append("\n");
        sb.append("Phone       : ").append(customer.getPhone()).append("\n");
        sb.append("ID Proof    : ").append(customer.getIdProof()).append("\n");
        sb.append("Room        : ").append(room.getRoomNumber())
                .append(" (").append(room.getRoomType()).append(")\n");
        sb.append("Check-in: ").append(customer.getCheckInDate()).append("\n");
        sb.append("Planned Checkout: ").append(customer.getExpectedCheckOut()).append("\n");
        sb.append("Actual Checkout: ").append(customer.getCheckOutDate()).append("\n");
        sb.append("Intended Stay        : ").append(customer.getStayDuration()).append(" day(s)\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("Room Charges : ₹%.2f%n", roomCharges));
        sb.append("\n--- Services ---\n");
        for (Customer.Service svc : customer.getServices()) {
            sb.append(svc.getLabel())
            .append(" - ₹")
            .append(String.format("%.2f", svc.getCost()))
            .append("\n");
        }
        sb.append("\n--- Charges ---\n");
        sb.append("Room Charges: ₹").append(String.format("%.2f", getRoomCharges())).append("\n");
        sb.append("Service Charges: ₹").append(String.format("%.2f", getServiceCharges())).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("TOTAL AMOUNT: ₹").append(String.format("%.2f", getTotalAmount())).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("\n--- Note ---\n");
        sb.append("Early checkout does not reduce charges.\n");
        sb.append("Full booking amount is applicable.\n");
        sb.append("========================================\n");
        sb.append("   Thank you for staying at OCENIA!\n");
        sb.append("========================================\n");
        return sb.toString();
    }

    // Getters
    public String getBillId() { return billId; }
    public Customer getCustomer() { return customer; }
    public Room getRoom() { return room; }
    public double getRoomCharges() { return roomCharges; }
    public double getServiceCharges() { return serviceCharges; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
}
