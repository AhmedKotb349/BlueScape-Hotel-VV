# BlueScape Hotel Management System - JavaFX application

Desktop application for the hotel system: room details and availability, booking, food orders and checkout.
It keeps the rules of the audited program and applies the corrections found in the audit (see the About tab).

## Requirements

- JDK 17 or newer
- Apache NetBeans 17 or newer (with Maven)
- Scene Builder (optional, to edit the screens)
- Internet connection the first time, so Maven can download JavaFX 17 and JUnit

## Run in NetBeans

1. File > Open Project, choose this folder (`hotel-app`).
2. Wait until NetBeans finishes loading the Maven dependencies.
3. Right-click the project > Run (or press F6). The action runs `javafx:run`.

If NetBeans asks for the main class, choose `com.bluescape.hotel.ui.MainApp`.

## Run from a terminal

    mvn javafx:run

## Run the tests

    mvn test

## Edit the screens in Scene Builder

1. NetBeans: Tools > Options > Java > JavaFX, set the Scene Builder home folder.
2. Open `src/main/resources/com/bluescape/hotel/ui/` and right-click any `.fxml` file > Open (Scene Builder).
3. Keep every `fx:id` and `onAction` name unchanged, because the controller classes use them.

Screens: `main.fxml` (window and tabs), `rooms.fxml`, `booking.fxml`, `order.fxml`, `checkout.fxml`, `about.fxml`.

## Structure

| Package | Content |
|---|---|
| `com.bluescape.hotel.model` | RoomType, MenuItem, Guest, FoodOrder, Booking, Bill |
| `com.bluescape.hotel.service` | HotelService: all business rules and saving, no user-interface code |
| `com.bluescape.hotel.ui` | JavaFX application and one controller per screen |

Room numbers: Luxury Double 1-10, Deluxe Double 11-30, Luxury Single 31-40, Deluxe Single 41-60.
Menu: 1 Sandwich 50, 2 Pasta 60, 3 Noodles 70, 4 Coke 30. Quantity 1 to 50 per order line, stay 1 to 365 nights.
Bookings are saved to `.bluescape/hotel-data.ser` in your user folder after every change.
