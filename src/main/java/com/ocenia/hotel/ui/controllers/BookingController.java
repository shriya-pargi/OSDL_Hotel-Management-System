package com.ocenia.hotel.ui.controllers;

import com.ocenia.hotel.model.*;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.service.BookingService;
import com.ocenia.hotel.service.RoomService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class BookingController implements Initializable {

    @FXML private TextField tfName, tfPhone, tfAge;
    @FXML private ComboBox<String> cbType, cbRoom, cbIdProof;
    @FXML private DatePicker dpCheckIn, dpCheckOut;
    @FXML private Label lblEstimate;

    @FXML private TableView<Booking> bookingTable;
    @FXML private TableColumn<Booking,String> colBId, colBCust, colBRoom, colBDate, colBStatus;

    private final BookingService bookingService = new BookingService();
    private final RoomService roomService = new RoomService();
    private final ObservableList<Booking> bookings = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Room type filter
        cbType.setItems(FXCollections.observableArrayList("Any", "Standard", "Deluxe", "Suite"));
        cbType.getSelectionModel().selectFirst();
        cbType.setOnAction(e -> refreshRoomCombo());

        // ID Proof options
        cbIdProof.setItems(FXCollections.observableArrayList("Aadhar", "Passport", "Other"));
        cbIdProof.getSelectionModel().selectFirst();

        // Default dates: today → tomorrow
        dpCheckIn.setValue(LocalDate.now());
        dpCheckOut.setValue(LocalDate.now().plusDays(1));

        refreshRoomCombo();

        // Update estimate whenever dates or room selection changes
        dpCheckIn.valueProperty().addListener((obs, o, n) -> updateEstimate());
        dpCheckOut.valueProperty().addListener((obs, o, n) -> updateEstimate());
        cbRoom.setOnAction(e -> updateEstimate());

        setupBookingTable();
        refreshBookings();
    }

    private void refreshRoomCombo() {
        String type = cbType.getValue();
        List<Room> available = roomService.getAllRooms().stream()
                .filter(r -> r.isAvailable()
                        && ("Any".equals(type) || type.equals(r.getRoomType())))
                .collect(Collectors.toList());

        cbRoom.setItems(FXCollections.observableArrayList(
                available.stream().map(Room::getRoomNumber).collect(Collectors.toList())));
        if (!available.isEmpty()) cbRoom.getSelectionModel().selectFirst();
        updateEstimate();
    }

    private void updateEstimate() {
        String roomNum = cbRoom.getValue();
        LocalDate checkIn  = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();

        if (roomNum == null || checkIn == null || checkOut == null
                || !checkOut.isAfter(checkIn)) {
            lblEstimate.setText("₹0.00");
            return;
        }

        int days = (int) ChronoUnit.DAYS.between(checkIn, checkOut);
        DataStore.getInstance().findRoom(roomNum).ifPresentOrElse(
                r -> lblEstimate.setText(String.format("₹%.2f", r.calculatePrice(days))),
                () -> lblEstimate.setText("₹0.00"));
    }

    @FXML void handleBook() {
        String name    = tfName.getText().trim();
        String phone   = tfPhone.getText().trim();
        String room    = cbRoom.getValue();
        String idProof = cbIdProof.getValue();
        LocalDate checkIn  = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();

        // Validate
        if (name.isEmpty() || phone.isEmpty()) {
            alert("Name and phone are required."); return;
        }
        if (!phone.matches("\\d{10}")) {
            alert("Phone number must be exactly 10 digits."); return;
        }
        if (room == null) {
            alert("No available room selected."); return;
        }
        if (checkIn == null || checkOut == null) {
            alert("Check-in and check-out dates are required."); return;
        }
        if (!checkOut.isAfter(checkIn)) {
            alert("Check-out date must be after check-in date."); return;
        }
        if (idProof == null || idProof.isEmpty()) {
            alert("ID Proof is required."); return;
        }

        int age;
        try {
            age = Integer.parseInt(tfAge.getText().trim());
        } catch (NumberFormatException e) {
            alert("Please enter a valid age."); return;
        }
        if (age <= 18) {
            alert("Guest age must be greater than 18."); return;
        }

        Optional<Booking> result = bookingService.bookRoom(
                name, phone, room, checkIn, checkOut, idProof, age);
        if (result.isPresent()) {
            showSuccess("Booking confirmed! Room " + room + " for " + name);
            clearForm();
        } else {
            alert("Room unavailable. Added to waiting queue.");
        }
        refreshRoomCombo();
        refreshBookings();
    }

    @FXML void handleAutoBook() {
        String name    = tfName.getText().trim();
        String phone   = tfPhone.getText().trim();
        String type    = cbType.getValue();
        String idProof = cbIdProof.getValue();
        LocalDate checkIn  = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();

        if (name.isEmpty() || phone.isEmpty()) {
            alert("Name and phone required for auto-booking."); return;
        }
        if (!phone.matches("\\d{10}")) {
            alert("Phone number must be exactly 10 digits."); return;
        }
        if (checkIn == null || checkOut == null) {
            alert("Check-in and check-out dates are required."); return;
        }
        if (!checkOut.isAfter(checkIn)) {
            alert("Check-out date must be after check-in date."); return;
        }
        if (idProof == null || idProof.isEmpty()) {
            alert("ID Proof is required."); return;
        }

        int age;
        try {
            age = Integer.parseInt(tfAge.getText().trim());
        } catch (NumberFormatException e) {
            alert("Please enter a valid age."); return;
        }
        if (age <= 18) {
            alert("Guest age must be greater than 18."); return;
        }

        Optional<Booking> result = bookingService.autoBook(
                name, phone, "Any".equals(type) ? null : type,
                checkIn, checkOut, idProof, age);
        if (result.isPresent()) {
            showSuccess("Auto-booked: Room " + result.get().getRoomNumber());
            clearForm();
        } else {
            alert("No available rooms. Added to waiting queue.");
        }
        refreshRoomCombo();
        refreshBookings();
    }

    private void setupBookingTable() {
        colBId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookingId()));
        colBCust.setCellValueFactory(c -> {
            String cid = c.getValue().getCustomerId();
            return DataStore.getInstance().findCustomer(cid)
                    .map(cu -> new SimpleStringProperty(cu.getName()))
                    .orElse(new SimpleStringProperty(cid));
        });
        colBRoom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRoomNumber()));
        colBDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookingDate().toString()));
        colBStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        bookingTable.setItems(bookings);
    }

    private void refreshBookings() {
        bookings.setAll(DataStore.getInstance().getBookings());
    }

    private void clearForm() {
        tfName.clear();
        tfPhone.clear();
        tfAge.clear();
        cbType.getSelectionModel().selectFirst();
        cbIdProof.getSelectionModel().selectFirst();
        dpCheckIn.setValue(LocalDate.now());
        dpCheckOut.setValue(LocalDate.now().plusDays(1));
    }

    private void alert(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }

    private void showSuccess(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
