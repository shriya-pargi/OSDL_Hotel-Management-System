package com.ocenia.hotel.threads;

import com.ocenia.hotel.model.Room;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.repository.DatabaseManager;
import com.ocenia.hotel.util.Constants;
import com.ocenia.hotel.util.Logger;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Randomly simulates a complaint on an occupied room.
 */
public class ComplaintSimulatorThread extends Thread {
    private final Random random = new Random();

    public ComplaintSimulatorThread() {
        super("ComplaintSimulatorThread");
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                Thread.sleep(Constants.COMPLAINT_INTERVAL);

                DataStore store = DataStore.getInstance();
                DatabaseManager db = DatabaseManager.getInstance();

                List<Room> occupied = store.getRooms().stream()
                        .filter(r -> r.getStatus() == Room.RoomStatus.OCCUPIED)
                        .collect(Collectors.toList());

                if (!occupied.isEmpty()) {
                    Room target = occupied.get(random.nextInt(occupied.size()));
                    target.setStatus(Room.RoomStatus.COMPLAINT);
                    db.upsertRoom(target.getRoomNumber(), target.getRoomType(),
                            target.getBasePrice(), Room.RoomStatus.COMPLAINT.name());
                    Logger.log("COMPLAINT", "Complaint registered for room "
                            + target.getRoomNumber() + "!");
                }

            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }
}
