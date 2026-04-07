package com.ocenia.hotel.service;

import com.ocenia.hotel.model.*;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.repository.DatabaseManager;
import com.ocenia.hotel.util.Logger;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class RoomService {
    private final DataStore store = DataStore.getInstance();
    private final DatabaseManager db = DatabaseManager.getInstance();
    private BookingService bookingService;

    private BookingService getBookingService() {
        if (bookingService == null) bookingService = new BookingService();
        return bookingService;
    }

    public void addRoom(Room room) {
        store.addRoom(room);
        db.upsertRoom(room.getRoomNumber(), room.getRoomType(),
                room.getBasePrice(), room.getStatus().name());
        Logger.log("ROOM", "Room added: " + room.getRoomNumber()
                + " (" + room.getRoomType() + ") @ ₹" + room.getBasePrice());
    }

    public boolean roomExists(String roomNumber) {
        return store.getRooms().stream()
                .anyMatch(r -> r.getRoomNumber().equals(roomNumber));
    }

    public void removeRoom(String roomNumber) {
        store.removeRoom(roomNumber);
        db.deleteRoom(roomNumber);
        Logger.log("ROOM", "Room removed: " + roomNumber);
    }

    public List<Room> getAllRooms() {
        return store.getRooms();
    }

    public List<Room> filterByStatus(Room.RoomStatus status) {
        return store.getRooms().stream()
                .filter(r -> r.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Room> searchRooms(String query) {
        String q = query.toLowerCase();
        return store.getRooms().stream()
                .filter(r -> r.getRoomNumber().toLowerCase().contains(q)
                        || r.getRoomType().toLowerCase().contains(q)
                        || r.getStatus().name().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public Optional<Room> getAvailableRoom(String type) {
        return store.getRooms().stream()
                .filter(r -> r.isAvailable() &&
                        (type == null || r.getRoomType().equalsIgnoreCase(type)))
                .findFirst();
    }

    public Optional<Room> findRoom(String roomNumber) {
        return store.findRoom(roomNumber);
    }

    public void updateRoomStatus(String roomNumber, Room.RoomStatus status) {
        store.findRoom(roomNumber).ifPresent(r -> {
            r.setStatus(status);
            db.upsertRoom(r.getRoomNumber(), r.getRoomType(),
                    r.getBasePrice(), status.name());
            Logger.log("ROOM", "Room " + roomNumber + " status → " + status);
            if (status == Room.RoomStatus.AVAILABLE) {
                getBookingService().processWaitingQueue(roomNumber);
            }
        });
    }

    public int getAvailableCount() {
        return (int) store.getRooms().stream()
                .filter(Room::isAvailable).count();
    }

    public int getOccupiedCount() {
        return (int) store.getRooms().stream()
                .filter(r -> r.getStatus() == Room.RoomStatus.OCCUPIED).count();
    }
}
