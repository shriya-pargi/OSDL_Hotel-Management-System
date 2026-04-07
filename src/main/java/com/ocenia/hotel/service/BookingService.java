package com.ocenia.hotel.service;

import com.ocenia.hotel.model.*;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.repository.DatabaseManager;
import com.ocenia.hotel.util.Logger;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public class BookingService {
    private final DataStore store = DataStore.getInstance();
    private final DatabaseManager db = DatabaseManager.getInstance();
    private final RoomService roomService = new RoomService();

    /**
     * Book a specific room for a customer.
     * Returns the booking if successful, empty if room not available.
     */
    public Optional<Booking> bookRoom(String customerName, String phone,
                                       String roomNumber, int days) {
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

        String customerId = "C" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Customer customer = new Customer(customerId, customerName, phone,
                roomNumber, LocalDate.now(), days);
        store.addCustomer(customer);
        db.upsertCustomer(customerId, customerName, phone, roomNumber,
                LocalDate.now().toString(), days);

        room.setStatus(Room.RoomStatus.OCCUPIED);
        room.setCurrentCustomerId(customerId);
        db.upsertRoom(room.getRoomNumber(), room.getRoomType(),
                room.getBasePrice(), Room.RoomStatus.OCCUPIED.name());

        String bookingId = "B" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Booking booking = new Booking(bookingId, customerId, roomNumber, LocalDate.now());
        store.addBooking(booking);

        Logger.log("BOOKING", "Booked: " + customerName + " in room " + roomNumber
                + " for " + days + " day(s).");
        return Optional.of(booking);
    }

    /**
     * Auto-book the first available room of a given type.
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
}
