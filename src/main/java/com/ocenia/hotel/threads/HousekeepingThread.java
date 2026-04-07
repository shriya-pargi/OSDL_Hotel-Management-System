package com.ocenia.hotel.threads;

import com.ocenia.hotel.model.Room;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.repository.DatabaseManager;
import com.ocenia.hotel.util.Constants;
import com.ocenia.hotel.util.Logger;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Simulates housekeeping: DIRTY → CLEANING → AVAILABLE
 */
public class HousekeepingThread extends Thread {

    public HousekeepingThread() {
        super("HousekeepingThread");
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                Thread.sleep(Constants.HOUSEKEEPING_INTERVAL);

                DataStore store = DataStore.getInstance();
                DatabaseManager db = DatabaseManager.getInstance();

                // Progress DIRTY → CLEANING
                List<Room> dirty = store.getRooms().stream()
                        .filter(r -> r.getStatus() == Room.RoomStatus.DIRTY)
                        .collect(Collectors.toList());
                for (Room r : dirty) {
                    r.setStatus(Room.RoomStatus.CLEANING);
                    db.upsertRoom(r.getRoomNumber(), r.getRoomType(),
                            r.getBasePrice(), Room.RoomStatus.CLEANING.name());
                    Logger.log("HOUSEKEEPING", "Room " + r.getRoomNumber()
                            + ": DIRTY → CLEANING");
                }

                Thread.sleep(Constants.HOUSEKEEPING_INTERVAL);

                // Progress CLEANING → AVAILABLE
                List<Room> cleaning = store.getRooms().stream()
                        .filter(r -> r.getStatus() == Room.RoomStatus.CLEANING)
                        .collect(Collectors.toList());
                for (Room r : cleaning) {
                    r.setStatus(Room.RoomStatus.AVAILABLE);
                    db.upsertRoom(r.getRoomNumber(), r.getRoomType(),
                            r.getBasePrice(), Room.RoomStatus.AVAILABLE.name());
                    Logger.log("HOUSEKEEPING", "Room " + r.getRoomNumber()
                            + ": CLEANING → AVAILABLE");
                }

            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }
}
