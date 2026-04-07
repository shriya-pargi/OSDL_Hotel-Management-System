package com.ocenia.hotel.ui.controllers;

import com.ocenia.hotel.model.Customer;
import com.ocenia.hotel.repository.DataStore;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class CustomersController implements Initializable {

    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer,String> colId, colName, colPhone, colRoom,
            colIdProof, colCheckin, colDays, colCheckout, colOverdue;

    private final ObservableList<Customer> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colPhone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        colRoom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRoomNumber()));

        // ID Proof column
        colIdProof.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getIdProof()));

        colCheckin.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCheckInDate().toString()));
        colDays.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getStayDuration())));
        colCheckout.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getExpectedCheckOut().toString()));

        // Overdue: compare current date against expected check-out
        colOverdue.setCellValueFactory(c -> {
            Customer cu = c.getValue();
            String label;
            if (LocalDate.now().isAfter(cu.getExpectedCheckOut())) {
                label = "⚠ OVERDUE";
            } else {
                label = "Active";
            }
            return new SimpleStringProperty(label);
        });

        colOverdue.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                if (!empty) {
                    setStyle(item != null && item.startsWith("⚠")
                            ? "-fx-text-fill:#e74c3c; -fx-font-weight:bold;"
                            : "-fx-text-fill:#27ae60;");
                }
            }
        });

        customerTable.setItems(data);
        data.setAll(DataStore.getInstance().getCustomers());
    }
}
