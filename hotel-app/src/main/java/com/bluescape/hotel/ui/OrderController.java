package com.bluescape.hotel.ui;

import com.bluescape.hotel.model.Booking;
import com.bluescape.hotel.model.FoodOrder;
import com.bluescape.hotel.model.MenuItem;
import com.bluescape.hotel.service.HotelService;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** "Order food" tab: add menu items to the account of a booked room. */
public class OrderController {

    @FXML private ComboBox<Integer> roomBox;
    @FXML private Label guestLabel;
    @FXML private ComboBox<MenuItem> itemBox;
    @FXML private Spinner<Integer> qtySpinner;
    @FXML private TableView<FoodOrder> ordersTable;
    @FXML private TableColumn<FoodOrder, String> itemCol;
    @FXML private TableColumn<FoodOrder, Integer> qtyCol;
    @FXML private TableColumn<FoodOrder, Long> priceCol;
    @FXML private Label totalLabel;

    private final HotelService service = AppContext.service();

    @FXML
    private void initialize() {
        itemBox.setItems(FXCollections.observableArrayList(MenuItem.values()));
        itemBox.getSelectionModel().selectFirst();
        qtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, FoodOrder.MAX_QUANTITY, 1));
        qtySpinner.setEditable(true);
        itemCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getItem().getLabel()));
        qtyCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getQuantity()));
        priceCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPrice()));
        roomBox.valueProperty().addListener((obs, old, now) -> showOrders());
        service.addChangeListener(() -> Platform.runLater(this::refresh));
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
        showOrders();
    }

    private void showOrders() {
        Integer room = roomBox.getValue();
        Optional<Booking> b = room == null ? Optional.empty() : service.find(room);
        if (b.isPresent()) {
            guestLabel.setText("Guest: " + b.get().getMainGuest().getName() + " - " + b.get().getType());
            ordersTable.setItems(FXCollections.observableArrayList(b.get().getOrders()));
            totalLabel.setText("Food total: " + b.get().getFoodTotal());
        } else {
            guestLabel.setText("No booked room selected");
            ordersTable.setItems(FXCollections.<FoodOrder>observableArrayList());
            totalLabel.setText("Food total: 0");
        }
    }

    @FXML
    private void onAdd() {
        Integer room = roomBox.getValue();
        MenuItem item = itemBox.getValue();
        if (room == null || item == null) {
            Dialogs.error("Choose a booked room and a menu item first.");
            return;
        }
        try {
            FoodOrder o = service.orderFood(room, item.getCode(), Dialogs.valueOf(qtySpinner));
            AppContext.status("Room " + room + ": " + o.getQuantity() + " x " + item.getLabel() + " = " + o.getPrice());
        } catch (IllegalArgumentException | IllegalStateException e) {
            Dialogs.error(e.getMessage());
        }
    }
}
