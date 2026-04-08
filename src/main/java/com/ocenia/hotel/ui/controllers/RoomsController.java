package com.ocenia.hotel.ui.controllers;
import com.ocenia.hotel.model.*;
import com.ocenia.hotel.service.RoomService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class RoomsController implements Initializable {

    @FXML private TextField tfRoomNumber, tfBasePrice, tfSearch;
    @FXML private ComboBox<String> cbRoomType, cbFilter;
    @FXML private TableView<Room> roomTable;
    @FXML private TableColumn<Room, String> colRoomNum, colType, colPrice, colStatus, colActions;

    private final RoomService roomService = new RoomService();
    private ObservableList<Room> roomList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbRoomType.setItems(FXCollections.observableArrayList("Standard", "Deluxe", "Suite"));
        cbRoomType.getSelectionModel().selectFirst();

        cbFilter.setItems(FXCollections.observableArrayList(
                "All", "AVAILABLE", "OCCUPIED", "DIRTY", "CLEANING", "COMPLAINT"));
        cbFilter.getSelectionModel().selectFirst();
        cbFilter.setOnAction(e -> applyFilter());

        setupTable();
        refreshTable(roomService.getAllRooms());
    }

    private void setupTable() {
        colRoomNum.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getRoomNumber()));
        colType.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getRoomType()));
        colPrice.setCellValueFactory(c ->
                new SimpleStringProperty("₹" + c.getValue().getBasePrice()));
        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStatus().name()));

        // Color-coded status cell
        colActions.setCellFactory(col -> new TableCell<>() {
            private final ComboBox<String> statusCombo = new ComboBox<>(
                FXCollections.observableArrayList(
                    "AVAILABLE", "OCCUPIED", "DIRTY", "CLEANING", "COMPLAINT"
                )
            );
            private final Button btnApply = new Button("✔");
            private final Button btnDelete = new Button("✕");
            {
                // Styling classes
                statusCombo.getStyleClass().add("status-dropdown");
                btnApply.getStyleClass().add("btn-apply");
                btnDelete.getStyleClass().add("btn-delete");
                statusCombo.setPrefWidth(130);
                // APPLY
                btnApply.setOnAction(e -> {
                    Room r = getTableView().getItems().get(getIndex());
                    String selected = statusCombo.getValue();
                    if (selected == null) return;
                    if ("OCCUPIED".equals(selected) && r.getCurrentCustomerId() == null) {
                        showAlert("Cannot mark OCCUPIED without a guest.");
                        return;
                    }
                    roomService.updateRoomStatus(
                        r.getRoomNumber(),
                        Room.RoomStatus.valueOf(selected)
                    );
                    refreshTable(roomService.getAllRooms());
                });
                // DELETE ❌
                btnDelete.setOnAction(e -> {
                    Room r = getTableView().getItems().get(getIndex());
                    if (r.getStatus() == Room.RoomStatus.OCCUPIED) {
                        showAlert("Cannot delete an occupied room.");
                        return;
                    }

                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "Delete room " + r.getRoomNumber() + "?",
                        ButtonType.YES, ButtonType.NO);
                        confirm.showAndWait().ifPresent(res -> {
                            if (res == ButtonType.YES) {
                                roomService.removeRoom(r.getRoomNumber());
                                refreshTable(roomService.getAllRooms());
                            }
                        });
                    });
                }
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                        return;
                    }
                    Room r = getTableView().getItems().get(getIndex());
                    statusCombo.setValue(r.getStatus().name());
                    HBox box = new HBox(6, statusCombo, btnApply, btnDelete);
                    box.setStyle("-fx-alignment: CENTER_LEFT;");
                    setGraphic(box);
                }
            });

        roomTable.setItems(roomList);
    }

    @FXML void handleAddRoom() {
        String num = tfRoomNumber.getText().trim();
        String type = cbRoomType.getValue();
        String priceStr = tfBasePrice.getText().trim();

        if (!num.matches("\\d+")) {
            showAlert("Room number must contain only digits.");
            return;
        }
        // UI-level validation (mirrors model constraints)
        if (num.isEmpty()) {
            showAlert("Room number must not be empty.");
            return;
        }
        if ("0".equals(num)) {
            showAlert("Room number '0' is not valid.");
            return;
        }
        if (priceStr.isEmpty()) {
            showAlert("Base price is required.");
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException ex) {
            showAlert("Base price must be a valid number.");
            return;
        }
        if (price <= 0) {
            showAlert("Base price must be greater than 0.");
            return;
        }

        try {
            Room room = switch (type) {
                case "Deluxe" -> new DeluxeRoom(num, price);
                case "Suite"  -> new SuiteRoom(num, price);
                default       -> new StandardRoom(num, price);
            };
            roomService.addRoom(room);
            handleClear();
            refreshTable(roomService.getAllRooms());
        } catch (IllegalArgumentException ex) {
            showAlert("Validation error: " + ex.getMessage());
        }
    }

    @FXML void handleClear() {
        tfRoomNumber.clear();
        tfBasePrice.clear();
        cbRoomType.getSelectionModel().selectFirst();
    }

    @FXML void handleSearch() {
        String q = tfSearch.getText().trim();
        refreshTable(q.isEmpty() ? roomService.getAllRooms() : roomService.searchRooms(q));
    }

    private void applyFilter() {
        String filter = cbFilter.getValue();
        if ("All".equals(filter)) {
            refreshTable(roomService.getAllRooms());
        } else {
            Room.RoomStatus status = Room.RoomStatus.valueOf(filter);
            refreshTable(roomService.filterByStatus(status));
        }
    }

    private void refreshTable(List<Room> rooms) {
        roomList.setAll(rooms);
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
