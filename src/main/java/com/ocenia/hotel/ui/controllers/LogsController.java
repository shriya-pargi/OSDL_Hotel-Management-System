package com.ocenia.hotel.ui.controllers;

import com.ocenia.hotel.util.Logger;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;

import java.net.URL;
import java.util.ResourceBundle;

public class LogsController implements Initializable {

    @FXML private ListView<String> logList;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        logList.setItems(Logger.getLogs());
        // Auto-scroll to newest
        Logger.getLogs().addListener(
                (javafx.collections.ListChangeListener<String>) c -> {
                    if (!logList.getItems().isEmpty())
                        logList.scrollTo(0);
                });
    }

    @FXML void handleClear() {
        Logger.getLogs().clear();
    }
}
