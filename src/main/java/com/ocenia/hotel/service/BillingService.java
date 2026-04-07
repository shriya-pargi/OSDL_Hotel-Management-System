package com.ocenia.hotel.service;

import com.ocenia.hotel.model.*;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.repository.DatabaseManager;
import com.ocenia.hotel.util.Logger;

import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

public class BillingService {
    private final DataStore store = DataStore.getInstance();
    private final DatabaseManager db = DatabaseManager.getInstance();
    private final RoomService roomService = new RoomService();

    /**
     * Checkout: generate bill, update statuses, persist.
     */
    public Optional<Bill> checkout(String roomNumber) {
        Optional<Room> roomOpt = store.findRoom(roomNumber);
        Optional<Customer> custOpt = store.findCustomerByRoom(roomNumber);

        if (roomOpt.isEmpty() || custOpt.isEmpty()) {
            Logger.log("CHECKOUT", "Room or customer not found for: " + roomNumber);
            return Optional.empty();
        }

        Room room = roomOpt.get();
        Customer customer = custOpt.get();
        customer.setCheckOutDate(java.time.LocalDate.now());
        String billId = "INV" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Bill bill = new Bill(billId, customer, room);
        store.addBill(bill);
        store.addRevenue(bill.getTotalAmount());

        db.saveBillRecord(billId, customer.getId(), roomNumber,
                bill.getRoomCharges(), bill.getServiceCharges(), bill.getTotalAmount(),
                bill.getGeneratedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Update room status: OCCUPIED → DIRTY
        roomService.updateRoomStatus(roomNumber, Room.RoomStatus.DIRTY);
        room.setCurrentCustomerId(null);

        // Remove active customer
        store.removeCustomer(customer.getId());
        db.deleteCustomer(customer.getId());

        // Update booking status
        store.getBookings().stream()
                .filter(b -> b.getRoomNumber().equals(roomNumber)
                        && b.getStatus() == Booking.BookingStatus.ACTIVE)
                .forEach(b -> b.setStatus(Booking.BookingStatus.CHECKED_OUT));

        Logger.log("CHECKOUT", "Checked out: " + customer.getName()
                + " | Bill: ₹" + String.format("%.2f", bill.getTotalAmount()));
        return Optional.of(bill);
    }

    /**
     * Add a service to a customer's account.
     */
    public void addService(String roomNumber, Customer.Service service) {
        store.findCustomerByRoom(roomNumber).ifPresent(c -> {
            c.addService(service);
            Logger.log("SERVICE", service.getLabel() + " added for room " + roomNumber);
        });
    }

    /**
     * Export bill to TXT file.
     */
    public String exportBillToFile(Bill bill) {
        String filename = "data/bill_" + bill.getBillId() + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.print(bill.formatBill());
            Logger.log("EXPORT", "Bill exported: " + filename);
            return filename;
        } catch (IOException e) {
            Logger.log("ERROR", "Export failed: " + e.getMessage());
            return null;
        }
    }
}
