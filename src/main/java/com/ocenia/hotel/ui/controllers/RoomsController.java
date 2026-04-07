package com.ocenia.hotel.ui.controllers;

import com.ocenia.hotel.model.*;
import com.ocenia.hotel.service.RoomService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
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
                new SimpleStringProperty("₹" + String.format("%.0f", c.getValue().getBasePrice())));
        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStatus().name()));

        // Color-coded status cell
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("status-available", "status-occupied",
                        "status-dirty", "status-cleaning", "status-complaint");
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    getStyleClass().add(switch (item) {
                        case "AVAILABLE" -> "status-available";
                        case "OCCUPIED"  -> "status-occupied";
                        case "DIRTY"     -> "status-dirty";
                        case "CLEANING"  -> "status-cleaning";
                        case "COMPLAINT" -> "status-complaint";
                        default          -> "";
                    });
                }
            }
        });

        // Actions column — full status dropdown + Apply + Delete
        colActions.setCellFactory(col -> new TableCell<>() {
            private final ComboBox<String> statusCombo = new ComboBox<>(
                FXCollections.observableArrayList(
                    "AVAILABLE", "OCCUPIED", "DIRTY", "CLEANING", "COMPLAINT"));
            private final Button btnApply  = new Button("Apply");
            private final Button btnDelete = new Button("✕");

            {
                statusCombo.getStyleClass().add("action-combo");
                statusCombo.setPrefWidth(118);
                btnApply.getStyleClass().add("btn-table-action");
                btnDelete.getStyleClass().add("btn-table-delete");

                btnApply.setOnAction(e -> {
                    int idx = getIndex();
                    if (idx < 0 || idx >= getTableView().getItems().size()) return;
                    Room r = getTableView().getItems().get(idx);
                    String selected = statusCombo.getValue();
                    if (selected == null) return;
                    if ("OCCUPIED".equals(selected) && r.getCurrentCustomerId() == null) {
                        showAlert(Alert.AlertType.WARNING, "Cannot set OCCUPIED",
                            "No guest is currently checked in to this room.");
                        return;
                    }
                    roomService.updateRoomStatus(r.getRoomNumber(),
                            Room.RoomStatus.valueOf(selected));
                    refreshTable(getCurrentRoomList());
                });

                btnDelete.setOnAction(e -> {
                    int idx = getIndex();
                    if (idx < 0 || idx >= getTableView().getItems().size()) return;
                    Room r = getTableView().getItems().get(idx);
                    if (r.getStatus() == Room.RoomStatus.OCCUPIED) {
                        showAlert(Alert.AlertType.WARNING, "Cannot Delete",
                            "Room " + r.getRoomNumber() + " is occupied. Please checkout the guest first.");
                        return;
                    }
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "Delete room " + r.getRoomNumber() + "? This cannot be undone.",
                        ButtonType.YES, ButtonType.NO);
                    confirm.setTitle("Confirm Deletion");
                    confirm.setHeaderText(null);
                    confirm.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.YES) {
                            roomService.removeRoom(r.getRoomNumber());
                            refreshTable(getCurrentRoomList());
                        }
                    });
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                int idx = getIndex();
                if (idx < 0 || idx >= getTableView().getItems().size()) { setGraphic(null); return; }
                Room r = getTableView().getItems().get(idx);
                statusCombo.setValue(r.getStatus().name());
                HBox box = new HBox(5, statusCombo, btnApply, btnDelete);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });

        roomTable.setItems(roomList);
    }

    private List<Room> getCurrentRoomList() {
        String filter = cbFilter.getValue();
        if (filter == null || "All".equals(filter)) return roomService.getAllRooms();
        try {
            return roomService.filterByStatus(Room.RoomStatus.valueOf(filter));
        } catch (IllegalArgumentException e) {
            return roomService.getAllRooms();
        }
    }

    @FXML void handleAddRoom() {
        String num = tfRoomNumber.getText().trim();
        String type = cbRoomType.getValue();
        String priceStr = tfBasePrice.getText().trim();

        if (num.isEmpty() || priceStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error",
                    "Room number and base price are both required.");
            return;
        }
        if (roomService.roomExists(num)) {
            showAlert(Alert.AlertType.WARNING, "Duplicate Room",
                    "Room " + num + " already exists in the system.");
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Invalid Price",
                    "Please enter a valid positive number for price.");
            return;
        }

        Room room = switch (type) {
            case "Deluxe" -> new DeluxeRoom(num, price);
            case "Suite"  -> new SuiteRoom(num, price);
            default       -> new StandardRoom(num, price);
        };
        roomService.addRoom(room);
        handleClear();
        cbFilter.getSelectionModel().selectFirst();
        refreshTable(roomService.getAllRooms());
    }

    @FXML void handleClear() {
        tfRoomNumber.clear();
        tfBasePrice.clear();
        cbRoomType.getSelectionModel().selectFirst();
        tfRoomNumber.requestFocus();
    }

    @FXML void handleSearch() {
        String q = tfSearch.getText().trim();
        if (q.isEmpty()) {
            applyFilter();
        } else {
            refreshTable(roomService.searchRooms(q));
        }
    }

    private void applyFilter() {
        String filter = cbFilter.getValue();
        if ("All".equals(filter)) {
            refreshTable(roomService.getAllRooms());
        } else {
            try {
                Room.RoomStatus status = Room.RoomStatus.valueOf(filter);
                refreshTable(roomService.filterByStatus(status));
            } catch (IllegalArgumentException ignored) {
                refreshTable(roomService.getAllRooms());
            }
        }
    }

    private void refreshTable(List<Room> rooms) {
        roomList.setAll(rooms);
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
