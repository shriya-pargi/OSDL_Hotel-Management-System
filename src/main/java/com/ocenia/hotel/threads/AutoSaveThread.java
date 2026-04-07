package com.ocenia.hotel.threads;

import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.repository.DatabaseManager;
import com.ocenia.hotel.model.Room;
import com.ocenia.hotel.util.Constants;
import com.ocenia.hotel.util.Logger;

public class AutoSaveThread extends Thread {

    public AutoSaveThread() {
        super("AutoSaveThread");
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                Thread.sleep(Constants.AUTO_SAVE_INTERVAL);
                DataStore store = DataStore.getInstance();
                store.save();

                // Sync rooms to SQLite
                DatabaseManager db = DatabaseManager.getInstance();
                for (Room room : store.getRooms()) {
                    db.upsertRoom(room.getRoomNumber(), room.getRoomType(),
                            room.getBasePrice(), room.getStatus().name());
                }
                Logger.log("AUTO-SAVE", "Periodic save completed.");
            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }
}
