package com.bluescape.hotel.ui;

import com.bluescape.hotel.model.Booking;
import com.bluescape.hotel.model.RoomType;
import com.bluescape.hotel.service.HotelService;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** "Rooms" tab: room details, availability and the status of every room of the chosen type. */
public class RoomsController {

    /** One row of the room table. */
    public record RoomRow(int number, String status, String guest, String nights) { }

    @FXML private ComboBox<RoomType> typeBox;
    @FXML private TextArea featuresArea;
    @FXML private Label availabilityLabel;
    @FXML private TableView<RoomRow> roomTable;
    @FXML private TableColumn<RoomRow, Integer> numberCol;
    @FXML private TableColumn<RoomRow, String> statusCol;
    @FXML private TableColumn<RoomRow, String> guestCol;
    @FXML private TableColumn<RoomRow, String> nightsCol;

    private final HotelService service = AppContext.service();

    @FXML
    private void initialize() {
        typeBox.setItems(FXCollections.observableArrayList(RoomType.values()));
        numberCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().number()));
        statusCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().status()));
        guestCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().guest()));
        nightsCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().nights()));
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
        featuresArea.setText(type.describe());
        int free = service.availability(type);
        availabilityLabel.setText("Rooms available: " + free + " of " + type.getRoomCount());
        List<RoomRow> rows = new ArrayList<>();
        for (int n = type.getFirstRoomNumber(); n <= type.getLastRoomNumber(); n++) {
            Optional<Booking> b = service.find(n);
            if (b.isPresent()) {
                rows.add(new RoomRow(n, "Occupied", b.get().getMainGuest().getName(),
                        String.valueOf(b.get().getNights())));
            } else {
                rows.add(new RoomRow(n, "Available", "", ""));
            }
        }
        roomTable.setItems(FXCollections.observableArrayList(rows));
    }
}
