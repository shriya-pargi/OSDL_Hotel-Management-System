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
        sb.append("Room        : ").append(room.getRoomNumber())
                .append(" (").append(room.getRoomType()).append(")\n");
        sb.append("Check-In    : ").append(customer.getCheckInDate()).append("\n");
        sb.append("Check-Out   : ").append(customer.getExpectedCheckOut()).append("\n");
        sb.append("Stay        : ").append(customer.getStayDuration()).append(" day(s)\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("Room Charges : ₹%.2f%n", roomCharges));
        sb.append("Services:\n");
        List<Customer.Service> svc = customer.getServices();
        if (svc.isEmpty()) {
            sb.append("  None\n");
        } else {
            for (Customer.Service s : svc) {
                sb.append(String.format("  %-10s : ₹%.2f%n", s.getLabel(), s.getCost()));
            }
        }
        sb.append(String.format("Service Total: ₹%.2f%n", serviceCharges));
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL AMOUNT : ₹%.2f%n", totalAmount));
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
