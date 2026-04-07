package com.ocenia.hotel.ui.controllers;

import com.ocenia.hotel.model.Bill;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.service.BillingService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class BillingController implements Initializable {

    @FXML private Label lblTotalRev, lblBillCount, lblAvgBill;
    @FXML private TableView<Bill> billTable;
    @FXML private TableColumn<Bill,String> colBillId, colCustName, colBillRoom,
            colRoomChg, colSvcChg, colTotalChg, colGenAt, colExport;

    private final BillingService billingService = new BillingService();
    private final ObservableList<Bill> bills = FXCollections.observableArrayList();
    private static final DateTimeFormatter DTF =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        refresh();
    }

    private void setupTable() {
        colBillId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBillId()));
        colCustName.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCustomer().getName()));
        colBillRoom.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getRoom().getRoomNumber()));
        colRoomChg.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("₹%.2f", c.getValue().getRoomCharges())));
        colSvcChg.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("₹%.2f", c.getValue().getServiceCharges())));
        colTotalChg.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("₹%.2f", c.getValue().getTotalAmount())));
        colGenAt.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getGeneratedAt().format(DTF)));

        colExport.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("📄 Export");
            { btn.getStyleClass().add("btn-table-action"); }
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty) { setGraphic(null); return; }
                btn.setOnAction(e -> {
                    Bill bill = getTableView().getItems().get(getIndex());
                    String path = billingService.exportBillToFile(bill);
                    if (path != null) {
                        Alert a = new Alert(Alert.AlertType.INFORMATION,
                                "Bill exported successfully:\n" + path, ButtonType.OK);
                        a.setTitle("Export Successful");
                        a.setHeaderText(null);
                        a.showAndWait();
                    } else {
                        Alert a = new Alert(Alert.AlertType.ERROR,
                                "Export failed. Check logs for details.", ButtonType.OK);
                        a.setTitle("Export Failed");
                        a.setHeaderText(null);
                        a.showAndWait();
                    }
                });
                setGraphic(btn);
            }
        });

        billTable.setItems(bills);
    }

    @FXML
    public void handleRefresh() {
        refresh();
    }

    private void refresh() {
        List<Bill> all = DataStore.getInstance().getBills();
        bills.setAll(all);
        double total = DataStore.getInstance().getTotalRevenue();
        lblTotalRev.setText(String.format("₹%.2f", total));
        lblBillCount.setText(String.valueOf(all.size()));
        double avg = all.isEmpty() ? 0 :
                all.stream().mapToDouble(Bill::getTotalAmount).average().orElse(0);
        lblAvgBill.setText(String.format("₹%.2f", avg));
    }
}
