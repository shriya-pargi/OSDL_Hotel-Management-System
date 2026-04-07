module com.ocenia.hotel {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.ocenia.hotel to javafx.fxml;
    opens com.ocenia.hotel.ui.controllers to javafx.fxml;
    opens com.ocenia.hotel.model to javafx.base;

    exports com.ocenia.hotel;
    exports com.ocenia.hotel.model;
    exports com.ocenia.hotel.service;
    exports com.ocenia.hotel.repository;
    exports com.ocenia.hotel.ui.controllers;
    exports com.ocenia.hotel.threads;
    exports com.ocenia.hotel.util;
}
