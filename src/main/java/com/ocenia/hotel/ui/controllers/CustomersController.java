package com.ocenia.hotel.ui.controllers;

import com.ocenia.hotel.model.Customer;
import com.ocenia.hotel.repository.DataStore;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;

public class CustomersController implements Initializable {

    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer,String> colId, colName, colPhone, colRoom,
            colCheckin, colDays, colCheckout, colOverdue;
    @FXML private Label lblGuestCount;

    private final ObservableList<Customer> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colPhone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        colRoom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRoomNumber()));
        colCheckin.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCheckInDate().toString()));
        colDays.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getStayDuration())));
        colCheckout.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getExpectedCheckOut().toString()));
        colOverdue.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isOverdue() ? "⚠ OVERDUE" : "✓ Active"));

        colOverdue.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                if (!empty && item != null) {
                    if (item.startsWith("⚠")) {
                        setStyle("-fx-text-fill:#e74c3c; -fx-font-weight:bold;");
                    } else {
                        setStyle("-fx-text-fill:#27ae60; -fx-font-weight:bold;");
                    }
                } else {
                    setStyle("");
                }
            }
        });

        customerTable.setItems(data);
        refreshData();

        // Auto-refresh every 5 seconds
        Timeline autoRefresh = new Timeline(
                new KeyFrame(Duration.seconds(5), e -> refreshData()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();
    }

    @FXML
    public void handleRefresh() {
        refreshData();
    }

    private void refreshData() {
        data.setAll(DataStore.getInstance().getCustomers());
        if (lblGuestCount != null) {
            lblGuestCount.setText("Total Guests: " + data.size());
        }
    }
}
