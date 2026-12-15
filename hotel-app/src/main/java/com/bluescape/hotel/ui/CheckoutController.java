package com.bluescape.hotel.ui;

import com.bluescape.hotel.model.Bill;
import com.bluescape.hotel.model.Booking;
import com.bluescape.hotel.service.HotelService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;

import java.util.ArrayList;
import java.util.List;

/** "Checkout" tab: preview the bill, then check the guest out and free the room. */
public class CheckoutController {

    @FXML private ComboBox<Integer> roomBox;
    @FXML private TextArea billArea;

    private final HotelService service = AppContext.service();

    @FXML
    private void initialize() {
        service.addChangeListener(() -> Platform.runLater(this::refresh));
        roomBox.valueProperty().addListener((obs, old, now) -> preview());
        refresh();
    }

    private void refresh() {
        Integer keep = roomBox.getValue();
        List<Integer> occupied = new ArrayList<>();
        for (Booking b : service.allBookings()) {
            occupied.add(b.getRoomNumber());
        }
        roomBox.setItems(FXCollections.observableArrayList(occupied));
        if (keep != null && occupied.contains(keep)) {
            roomBox.setValue(keep);
        } else {
            roomBox.getSelectionModel().selectFirst();
        }
        preview();
    }

    private void preview() {
        Integer room = roomBox.getValue();
        if (room == null) {
            billArea.setText("No room is booked.");
            return;
        }
        try {
            billArea.setText(service.previewBill(room).toText());
        } catch (IllegalStateException e) {
            billArea.setText(e.getMessage());
        }
    }

    @FXML
    private void onCheckout() {
        Integer room = roomBox.getValue();
        if (room == null) {
            Dialogs.error("Choose a booked room first.");
            return;
        }
        if (!Dialogs.confirm("Check out room " + room + " and print the final bill?")) {
            return;
        }
        try {
            Bill bill = service.checkout(room);
            billArea.setText(bill.toText() + "\nChecked out successfully.");
            AppContext.status("Room " + room + " checked out. Total " + bill.getTotal());
        } catch (IllegalStateException e) {
            Dialogs.error(e.getMessage());
        }
    }
}
