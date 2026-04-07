package com.ocenia.hotel.service;

import com.ocenia.hotel.model.*;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.repository.DatabaseManager;
import com.ocenia.hotel.util.Logger;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;

public class BookingService {
    private final DataStore store = DataStore.getInstance();
    private final DatabaseManager db = DatabaseManager.getInstance();
    private final RoomService roomService = new RoomService();

    /**
     * Backward-compatible overload: book by number of days.
     * Uses today as check-in, derives check-out, uses placeholder idProof/age.
     */
    public Optional<Booking> bookRoom(String customerName, String phone,
                                       String roomNumber, int days) {
        LocalDate checkIn  = LocalDate.now();
        LocalDate checkOut = checkIn.plusDays(days);
        return bookRoom(customerName, phone, roomNumber, checkIn, checkOut, "Not Provided", 19);
    }

    /**
     * Full booking with explicit check-in / check-out dates, ID proof, and age.
     * Returns the booking if successful, empty if room not available.
     */
    public Optional<Booking> bookRoom(String customerName, String phone,
                                       String roomNumber,
                                       LocalDate checkIn, LocalDate checkOut,
                                       String idProof, int age) {
        Optional<Room> roomOpt = store.findRoom(roomNumber);
        if (roomOpt.isEmpty()) {
            Logger.log("BOOKING", "Room not found: " + roomNumber);
            return Optional.empty();
        }

        Room room = roomOpt.get();
        if (!room.isAvailable()) {
            Logger.log("BOOKING", "Room " + roomNumber + " not available. Adding to queue.");
            store.getWaitingQueue().add(customerName);
            return Optional.empty();
        }

        int days = (int) ChronoUnit.DAYS.between(checkIn, checkOut);

        String customerId = "C" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Customer customer = new Customer(customerId, customerName, phone,
                roomNumber, checkIn, checkOut, days, idProof, age);
        store.addCustomer(customer);
        db.upsertCustomer(customerId, customerName, phone, roomNumber,
                checkIn.toString(), days);

        roomService.updateRoomStatus(roomNumber, Room.RoomStatus.OCCUPIED);
        room.setCurrentCustomerId(customerId);
        db.upsertRoom(room.getRoomNumber(), room.getRoomType(),
                room.getBasePrice(), Room.RoomStatus.OCCUPIED.name());

        String bookingId = "B" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Booking booking = new Booking(bookingId, customerId, roomNumber, checkIn);
        store.addBooking(booking);

        Logger.log("BOOKING", "Booked: " + customerName + " in room " + roomNumber
                + " for " + days + " day(s). Check-out: " + checkOut);
        return Optional.of(booking);
    }

    /**
     * Auto-book the first available room of a given type (days overload).
     */
    public Optional<Booking> autoBook(String customerName, String phone,
                                       String roomType, int days) {
        Optional<Room> available = roomService.getAvailableRoom(roomType);
        if (available.isEmpty()) {
            Logger.log("BOOKING", "No available " + roomType + " rooms. Queued: " + customerName);
            store.getWaitingQueue().add(customerName);
            return Optional.empty();
        }
        return bookRoom(customerName, phone, available.get().getRoomNumber(), days);
    }
    
    public void processWaitingQueue(String roomNumber) {
        Queue<String> queue = store.getWaitingQueue();
        if (queue.isEmpty()) return;
        String customerName = queue.peek(); // don't remove yet
        // Try to find room again (same type)
        Optional<Room> roomOpt = roomService.findRoom(roomNumber);
        if (roomOpt.isEmpty()) return;
        Room room = roomOpt.get();
        Optional<Booking> booking = bookRoom(
            customerName,
            "N/A", // ⚠️ no phone stored
            room.getRoomNumber(),
            1 // ⚠️ default 1 day
            );
            if (booking.isPresent()) {
                queue.poll(); // remove from queue ONLY if success
                Logger.log("QUEUE", "Assigned room " + roomNumber +
                " to waiting customer " + customerName);
            }
        }
    
    /**
     * Auto-book with full date / idProof / age support.
     */
    public Optional<Booking> autoBook(String customerName, String phone,
                                       String roomType,
                                       LocalDate checkIn, LocalDate checkOut,
                                       String idProof, int age) {
        Optional<Room> available = roomService.getAvailableRoom(roomType);
        if (available.isEmpty()) {
            Logger.log("BOOKING", "No available " + roomType + " rooms. Queued: " + customerName);
            store.getWaitingQueue().add(customerName);
            return Optional.empty();
        }
        return bookRoom(customerName, phone, available.get().getRoomNumber(),
                checkIn, checkOut, idProof, age);
    }
}
