package com.ocenia.hotel.ui.controllers;

import com.ocenia.hotel.model.*;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.service.BillingService;
import com.ocenia.hotel.service.RoomService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CheckoutController implements Initializable {

    @FXML private ComboBox<String> cbOccupied;
    @FXML private VBox guestInfoCard;
    @FXML private Label lblGuestName, lblGuestPhone, lblGuestRoom,
            lblCheckin, lblStay, lblServices;
    @FXML private Label lblRoomCharge, lblSvcCharge, lblTotal;

    private final BillingService billingService = new BillingService();
    private final RoomService roomService = new RoomService();
    private Customer currentCustomer;
    private Room currentRoom;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refreshRoomCombo();
    }
    
    private void refreshRoomCombo() {
        List<Room> rooms = roomService.filterByStatus(Room.RoomStatus.OCCUPIED);
        System.out.println("OCCUPIED ROOMS: " + rooms.size()); // 👈 DEBUG
        List<String> occupied = rooms.stream()
            .map(Room::getRoomNumber)
            .collect(Collectors.toList());
        cbOccupied.setItems(FXCollections.observableArrayList(occupied));
    }

    @FXML void handleRoomSelect() {
        String roomNum = cbOccupied.getValue();
        if (roomNum == null) return;

        Optional<Room> roomOpt = DataStore.getInstance().findRoom(roomNum);
        Optional<Customer> custOpt = DataStore.getInstance().findCustomerByRoom(roomNum);

        if (roomOpt.isPresent() && custOpt.isPresent()) {
            currentRoom = roomOpt.get();
            currentCustomer = custOpt.get();
            populateInfo();
            guestInfoCard.setVisible(true);
            guestInfoCard.setManaged(true);
        }
    }

    private void populateInfo() {
        lblGuestName.setText(currentCustomer.getName());
        lblGuestPhone.setText(currentCustomer.getPhone());
        lblGuestRoom.setText(currentCustomer.getRoomNumber()
                + " (" + currentRoom.getRoomType() + ")");
        lblCheckin.setText(currentCustomer.getCheckInDate().toString());
        lblStay.setText(currentCustomer.getStayDuration() + " day(s)");
        refreshBillPreview();
    }

    private void refreshBillPreview() {
        double roomCharge = currentRoom.calculatePrice(currentCustomer.getStayDuration());
        double svcCharge = currentCustomer.getServiceTotal();
        lblRoomCharge.setText(String.format("₹%.2f", roomCharge));
        lblSvcCharge.setText(String.format("₹%.2f", svcCharge));
        lblTotal.setText(String.format("₹%.2f", roomCharge + svcCharge));

        List<Customer.Service> svcs = currentCustomer.getServices();
        if (svcs.isEmpty()) {
            lblServices.setText("Services: None");
        } else {
            lblServices.setText("Services: " + svcs.stream()
                    .map(Customer.Service::getLabel)
                    .collect(Collectors.joining(", ")));
        }
    }

    @FXML void addFood()    { addService(Customer.Service.FOOD); }
    @FXML void addLaundry() { addService(Customer.Service.LAUNDRY); }
    @FXML void addSpa()     { addService(Customer.Service.SPA); }

    private void addService(Customer.Service svc) {
        if (currentCustomer == null) return;
        billingService.addService(currentCustomer.getRoomNumber(), svc);
        refreshBillPreview();
    }

    @FXML void handleCheckout() {
        if (currentCustomer == null) return;
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Proceed with checkout?",
            ButtonType.YES, ButtonType.NO);
        
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        Optional<Bill> bill = billingService.checkout(currentCustomer.getRoomNumber());
        if (bill.isPresent()) {
            showBillDialog(bill.get());
            roomService.updateRoomStatus(
                currentCustomer.getRoomNumber(),
                Room.RoomStatus.AVAILABLE
            );
            guestInfoCard.setVisible(false);
            guestInfoCard.setManaged(false);
            currentCustomer = null;
            currentRoom = null;
            refreshRoomCombo();
        } else {
            new Alert(Alert.AlertType.ERROR, "Checkout failed.", ButtonType.OK).showAndWait();
        }
    }

    @FXML void handleRefresh() {
        refreshRoomCombo();
        if (currentCustomer != null) refreshBillPreview();
    }

    private void showBillDialog(Bill bill) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Checkout Successful");
        dialog.setHeaderText("Bill Generated — " + bill.getBillId());

        TextArea area = new TextArea(bill.formatBill());
        area.setEditable(false);
        area.setPrefSize(460, 340);
        area.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
        dialog.getDialogPane().setContent(area);

        ButtonType exportBtn = new ButtonType("Export TXT");
        dialog.getButtonTypes().add(exportBtn);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == exportBtn) {
                String path = billingService.exportBillToFile(bill);
                if (path != null)
                    new Alert(Alert.AlertType.INFORMATION,
                            "Bill exported to:\n" + path, ButtonType.OK).showAndWait();
            }
        });
    }
}
