package com.ocenia.hotel.util;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final ObservableList<String> logs = FXCollections.observableArrayList();
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void log(String category, String message) {
        String entry = String.format("[%s] [%-10s] %s",
                LocalDateTime.now().format(dtf), category, message);
        System.out.println(entry);

        // Update UI on JavaFX thread
        if (Platform.isFxApplicationThread()) {
            logs.add(0, entry);
            if (logs.size() > 200) logs.remove(logs.size() - 1);
        } else {
            Platform.runLater(() -> {
                logs.add(0, entry);
                if (logs.size() > 200) logs.remove(logs.size() - 1);
            });
        }
    }

    public static ObservableList<String> getLogs() {
        return logs;
    }
}
