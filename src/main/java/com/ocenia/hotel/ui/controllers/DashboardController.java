package com.ocenia.hotel.ui.controllers;

import com.ocenia.hotel.model.Room;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.service.RoomService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label lblTotalRooms, lblAvailable, lblOccupied,
            lblRevenue, lblOccupancyPct;
    @FXML private ProgressBar occupancyBar;
    @FXML private FlowPane roomCardsPane;
    @FXML private ListView<String> waitingList;

    private final RoomService roomService = new RoomService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refresh();

        // Auto-refresh every 3 seconds
        Timeline refresh = new Timeline(
                new KeyFrame(Duration.seconds(3), e -> refresh()));
        refresh.setCycleCount(Timeline.INDEFINITE);
        refresh.play();
    }

    private void refresh() {
        DataStore store = DataStore.getInstance();
        List<Room> rooms = store.getRooms();
        int total = rooms.size();
        int available = roomService.getAvailableCount();
        int occupied = roomService.getOccupiedCount();

        lblTotalRooms.setText(String.valueOf(total));
        lblAvailable.setText(String.valueOf(available));
        lblOccupied.setText(String.valueOf(occupied));
        lblRevenue.setText(String.format("₹%.0f", store.getTotalRevenue()));

        double pct = total > 0 ? (double) occupied / total : 0;
        occupancyBar.setProgress(pct);
        lblOccupancyPct.setText(String.format("%.0f%%", pct * 100));

        buildRoomCards(rooms);

        // Waiting queue
        waitingList.setItems(FXCollections.observableArrayList(store.getWaitingQueue()));
    }

    private void buildRoomCards(List<Room> rooms) {
        roomCardsPane.getChildren().clear();
        for (Room room : rooms) {
            VBox card = createRoomCard(room);
            roomCardsPane.getChildren().add(card);
        }
    }

    private VBox createRoomCard(Room room) {
        VBox card = new VBox(6);
        card.setPrefWidth(130);
        card.setPrefHeight(110);
        card.getStyleClass().addAll("room-card", getStatusStyle(room.getStatus()));

        Label numLabel = new Label("Room " + room.getRoomNumber());
        numLabel.getStyleClass().add("room-card-number");

        Label typeLabel = new Label(room.getRoomType());
        typeLabel.getStyleClass().add("room-card-type");

        Label statusLabel = new Label(room.getStatus().name());
        statusLabel.getStyleClass().add("room-card-status");

        Label priceLabel = new Label(String.format("₹%.0f/n", room.getBasePrice()));
        priceLabel.getStyleClass().add("room-card-price");

        card.getChildren().addAll(numLabel, typeLabel, statusLabel, priceLabel);
        card.setPadding(new javafx.geometry.Insets(12));

        Tooltip.install(card, new Tooltip(room.toString()));
        return card;
    }

    private String getStatusStyle(Room.RoomStatus status) {
        return switch (status) {
            case AVAILABLE  -> "room-available";
            case OCCUPIED   -> "room-occupied";
            case DIRTY      -> "room-dirty";
            case CLEANING   -> "room-cleaning";
            case COMPLAINT  -> "room-complaint";
        };
    }
}
