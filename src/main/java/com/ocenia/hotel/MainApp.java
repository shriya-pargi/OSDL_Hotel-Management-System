package com.ocenia.hotel;

import com.ocenia.hotel.repository.DatabaseManager;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.threads.AutoSaveThread;
import com.ocenia.hotel.threads.HousekeepingThread;
import com.ocenia.hotel.threads.ComplaintSimulatorThread;
import com.ocenia.hotel.util.Logger;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize database
        DatabaseManager.getInstance().initialize();

        // Load persisted data
        DataStore.getInstance().load();

        // Start background threads
        AutoSaveThread autoSave = new AutoSaveThread();
        autoSave.setDaemon(true);
        autoSave.start();

        HousekeepingThread housekeeping = new HousekeepingThread();
        housekeeping.setDaemon(true);
        housekeeping.start();

        ComplaintSimulatorThread complaints = new ComplaintSimulatorThread();
        complaints.setDaemon(true);
        complaints.start();

        Logger.log("SYSTEM", "OCENIA Hotel Management System started.");

        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/com/ocenia/hotel/fxml/MainWindow.fxml"));
        Scene scene = new Scene(loader.load(), 1280, 800);
        scene.getStylesheets().add(getClass().getResource(
                "/com/ocenia/hotel/css/pastel-theme.css").toExternalForm());

        primaryStage.setTitle("OCENIA Hotel Management System");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    @Override
    public void stop() {
        DataStore.getInstance().save();
        DatabaseManager.getInstance().close();
        Logger.log("SYSTEM", "Application shut down gracefully.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
