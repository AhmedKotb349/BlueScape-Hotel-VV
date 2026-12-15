package com.bluescape.hotel.ui;

import com.bluescape.hotel.service.HotelService;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Holds the one HotelService shared by all screens and the text of the status bar. */
public final class AppContext {

    private static HotelService service;
    private static final StringProperty STATUS = new SimpleStringProperty("Ready");

    private AppContext() { }

    public static synchronized void init() {
        if (service != null) {
            return;
        }
        Path file = Paths.get(System.getProperty("user.home"), ".bluescape", "hotel-data.ser");
        service = new HotelService(file);
        try {
            service.load();
            STATUS.set("Data loaded from " + file);
        } catch (IOException e) {
            STATUS.set("Starting with an empty hotel (" + e.getMessage() + ")");
        }
    }

    public static HotelService service() {
        init();
        return service;
    }

    public static StringProperty statusProperty() { return STATUS; }

    public static void status(String text) { STATUS.set(text); }
}
