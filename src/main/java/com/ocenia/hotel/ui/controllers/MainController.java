package com.ocenia.hotel.ui.controllers;

import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.util.Logger;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private Label clockLabel;
    @FXML private StackPane contentArea;

    @FXML private Button btnDashboard, btnRooms, btnCustomers,
            btnBooking, btnCheckout, btnBilling, btnLogs;

    private Button activeBtn;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        startClock();
        showDashboard();
    }

    private void startClock() {
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            clockLabel.setText(LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("EEE, dd MMM  HH:mm:ss")));
        }));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    @FXML void showDashboard()  { loadPage("Dashboard.fxml",  btnDashboard); }
    @FXML void showRooms()      { loadPage("Rooms.fxml",      btnRooms); }
    @FXML void showCustomers()  { loadPage("Customers.fxml",  btnCustomers); }
    @FXML void showBooking()    { loadPage("Booking.fxml",    btnBooking); }
    @FXML void showCheckout()   { loadPage("Checkout.fxml",   btnCheckout); }
    @FXML void showBilling()    { loadPage("Billing.fxml",    btnBilling); }
    @FXML void showLogs()       { loadPage("Logs.fxml",       btnLogs); }

    @FXML void handleSave() {
        DataStore.getInstance().save();
        Logger.log("MANUAL", "Manual save triggered.");
    }

    private void loadPage(String fxmlName, Button btn) {
        try {
            URL resource = getClass().getResource(
                    "/com/ocenia/hotel/fxml/" + fxmlName);
            Node page = FXMLLoader.load(resource);
            contentArea.getChildren().setAll(page);

            // Toggle active sidebar style
            if (activeBtn != null) {
                activeBtn.getStyleClass().remove("sidebar-btn-active");
            }
            btn.getStyleClass().add("sidebar-btn-active");
            activeBtn = btn;
        } catch (IOException e) {
            Logger.log("UI ERROR", "Failed to load " + fxmlName + ": " + e.getMessage());
        }
    }
}
