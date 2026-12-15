package com.bluescape.hotel.ui;

import com.bluescape.hotel.model.Booking;
import com.bluescape.hotel.model.Guest;
import com.bluescape.hotel.model.RoomType;
import com.bluescape.hotel.service.HotelService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** "Book" tab: choose a type and a free room, enter the guests and the number of nights. */
public class BookingController {

    @FXML private ComboBox<RoomType> typeBox;
    @FXML private ComboBox<Integer> roomBox;
    @FXML private Label rateLabel;
    @FXML private TextField name1Field;
    @FXML private TextField contact1Field;
    @FXML private ComboBox<String> gender1Box;
    @FXML private VBox guest2Box;
    @FXML private TextField name2Field;
    @FXML private TextField contact2Field;
    @FXML private ComboBox<String> gender2Box;
    @FXML private Spinner<Integer> nightsSpinner;
    @FXML private Label resultLabel;

    private final HotelService service = AppContext.service();

    @FXML
    private void initialize() {
        typeBox.setItems(FXCollections.observableArrayList(RoomType.values()));
        gender1Box.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));
        gender2Box.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));
        nightsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                HotelService.MIN_NIGHTS, HotelService.MAX_NIGHTS, 1));
        nightsSpinner.setEditable(true);
        typeBox.valueProperty().addListener((obs, old, now) -> refresh());
        service.addChangeListener(() -> Platform.runLater(this::refresh));
        typeBox.getSelectionModel().selectFirst();
        refresh();
    }

    private void refresh() {
        RoomType type = typeBox.getValue();
        if (type == null) {
            return;
        }
        roomBox.setItems(FXCollections.observableArrayList(service.availableRooms(type)));
        roomBox.getSelectionModel().selectFirst();
        rateLabel.setText("Charge per night: " + type.getRatePerNight());
        boolean twoGuests = type.isDouble();
        guest2Box.setVisible(twoGuests);
        guest2Box.setManaged(twoGuests);
    }

    @FXML
    private void onBook() {
        RoomType type = typeBox.getValue();
        Integer room = roomBox.getValue();
        if (type == null || room == null) {
            Dialogs.error("Choose a room type and a free room first.");
            return;
        }
        try {
            List<Guest> guests = new ArrayList<>();
            guests.add(new Guest(name1Field.getText(), contact1Field.getText(), gender1Box.getValue()));
            if (type.isDouble()) {
                guests.add(new Guest(name2Field.getText(), contact2Field.getText(), gender2Box.getValue()));
            }
            Booking b = service.book(room, guests, Dialogs.valueOf(nightsSpinner));
            String text = "Room " + b.getRoomNumber() + " booked for " + b.getMainGuest().getName()
                    + " - " + b.getNights() + " night(s), room charge " + b.getRoomCharge();
            resultLabel.setText(text);
            AppContext.status(text);
            clearForm();
        } catch (IllegalArgumentException | IllegalStateException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void clearForm() {
        name1Field.clear();
        contact1Field.clear();
        gender1Box.getSelectionModel().clearSelection();
        name2Field.clear();
        contact2Field.clear();
        gender2Box.getSelectionModel().clearSelection();
        nightsSpinner.getValueFactory().setValue(1);
    }
}
