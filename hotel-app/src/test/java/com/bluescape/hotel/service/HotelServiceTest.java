package com.bluescape.hotel.service;

import com.bluescape.hotel.model.Bill;
import com.bluescape.hotel.model.FoodOrder;
import com.bluescape.hotel.model.Guest;
import com.bluescape.hotel.model.RoomType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HotelServiceTest {

    private HotelService hotel;

    private static Guest guest(String name) {
        return new Guest(name, "01012345678", "Male");
    }

    private static List<Guest> two() {
        return Arrays.asList(guest("Ali"), guest("Mona"));
    }

    private static List<Guest> one() {
        return Arrays.asList(guest("Sara"));
    }

    @BeforeEach
    void setUp() {
        hotel = new HotelService(null);
    }

    @Test
    void newHotelHasAllRoomsFree() {
        assertEquals(10, hotel.availability(RoomType.LUXURY_DOUBLE));
        assertEquals(20, hotel.availability(RoomType.DELUXE_DOUBLE));
        assertEquals(10, hotel.availability(RoomType.LUXURY_SINGLE));
        assertEquals(20, hotel.availability(RoomType.DELUXE_SINGLE));
    }

    @Test
    void bookingReducesAvailability() {
        hotel.book(1, two(), 2);
        assertEquals(9, hotel.availability(RoomType.LUXURY_DOUBLE));
        assertFalse(hotel.availableRooms(RoomType.LUXURY_DOUBLE).contains(1));
        assertTrue(hotel.find(1).isPresent());
    }

    @Test
    void roomNumbersAtTheBoundariesMapToTheRightType() {
        assertEquals(RoomType.LUXURY_DOUBLE, RoomType.fromRoomNumber(1));
        assertEquals(RoomType.LUXURY_DOUBLE, RoomType.fromRoomNumber(10));
        assertEquals(RoomType.DELUXE_DOUBLE, RoomType.fromRoomNumber(11));
        assertEquals(RoomType.DELUXE_DOUBLE, RoomType.fromRoomNumber(30));
        assertEquals(RoomType.LUXURY_SINGLE, RoomType.fromRoomNumber(31));
        assertEquals(RoomType.LUXURY_SINGLE, RoomType.fromRoomNumber(40));
        assertEquals(RoomType.DELUXE_SINGLE, RoomType.fromRoomNumber(41));
        assertEquals(RoomType.DELUXE_SINGLE, RoomType.fromRoomNumber(60));
    }

    @Test
    void roomOutsideTheHotelIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> hotel.book(0, one(), 1));
        assertThrows(IllegalArgumentException.class, () -> hotel.book(61, one(), 1));
        assertThrows(IllegalArgumentException.class, () -> hotel.book(-5, one(), 1));
    }

    @Test
    void bookingAnOccupiedRoomIsRejectedAndKeepsTheFirstGuest() {
        hotel.book(31, one(), 1);
        assertThrows(IllegalStateException.class, () -> hotel.book(31, one(), 1));
        assertEquals("Sara", hotel.find(31).get().getMainGuest().getName());
    }

    @Test
    void doubleRoomNeedsTwoGuestsAndSingleRoomOne() {
        assertThrows(IllegalArgumentException.class, () -> hotel.book(1, one(), 1));
        assertThrows(IllegalArgumentException.class, () -> hotel.book(31, two(), 1));
        assertDoesNotThrow(() -> hotel.book(1, two(), 1));
        assertDoesNotThrow(() -> hotel.book(31, one(), 1));
    }

    @Test
    void nightsBoundaries() {
        assertThrows(IllegalArgumentException.class, () -> hotel.book(41, one(), 0));
        assertThrows(IllegalArgumentException.class, () -> hotel.book(41, one(), 366));
        assertDoesNotThrow(() -> hotel.book(41, one(), 1));
        assertDoesNotThrow(() -> hotel.book(42, one(), 365));
    }

    @Test
    void invalidGuestDataIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Guest("", "01012345678", "Male"));
        assertThrows(IllegalArgumentException.class, () -> new Guest("Ali", "abc", "Male"));
        assertThrows(IllegalArgumentException.class, () -> new Guest("Ali", "123", "Male"));
        assertThrows(IllegalArgumentException.class, () -> new Guest("Ali", "01012345678", ""));
    }

    @Test
    void foodIsPricedFromTheMenu() {
        hotel.book(1, two(), 1);
        assertEquals(100, hotel.orderFood(1, 1, 2).getPrice());   // Sandwich 50
        assertEquals(60, hotel.orderFood(1, 2, 1).getPrice());    // Pasta 60
        assertEquals(210, hotel.orderFood(1, 3, 3).getPrice());   // Noodles 70
        assertEquals(30, hotel.orderFood(1, 4, 1).getPrice());    // Coke 30
        assertEquals(400, hotel.find(1).get().getFoodTotal());
    }

    @Test
    void invalidMenuItemIsRejectedAndNothingIsStored() {
        hotel.book(1, two(), 1);
        assertThrows(IllegalArgumentException.class, () -> hotel.orderFood(1, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> hotel.orderFood(1, 5, 1));
        assertThrows(IllegalArgumentException.class, () -> hotel.orderFood(1, 7, 1));
        assertEquals(0, hotel.find(1).get().getOrders().size());
        // the old defect: item 7 was stored and checkout crashed - now checkout works
        assertEquals(4000, hotel.checkout(1).getTotal());
    }

    @Test
    void quantityBoundaries() {
        hotel.book(1, two(), 1);
        assertThrows(IllegalArgumentException.class, () -> hotel.orderFood(1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> hotel.orderFood(1, 1, -5));
        assertThrows(IllegalArgumentException.class, () -> hotel.orderFood(1, 1, 51));
        assertThrows(IllegalArgumentException.class, () -> hotel.orderFood(1, 1, Integer.MAX_VALUE));
        assertEquals(2500, hotel.orderFood(1, 1, FoodOrder.MAX_QUANTITY).getPrice());
    }

    @Test
    void orderForARoomThatIsNotBookedIsRejected() {
        assertThrows(IllegalStateException.class, () -> hotel.orderFood(5, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> hotel.orderFood(99, 1, 1));
    }

    @Test
    void billIsRoomChargeTimesNightsPlusFood() {
        hotel.book(1, two(), 3);          // 4000 x 3
        hotel.orderFood(1, 1, 2);         // 100
        hotel.orderFood(1, 4, 1);         // 30
        Bill bill = hotel.checkout(1);
        assertEquals(12000, bill.getRoomCharge());
        assertEquals(130, bill.getFoodTotal());
        assertEquals(12130, bill.getTotal());
        assertTrue(bill.toText().contains("TOTAL       : 12130"));
    }

    @Test
    void billNeverFallsBelowTheRoomCharge() {
        hotel.book(41, one(), 1);
        assertThrows(IllegalArgumentException.class, () -> hotel.orderFood(41, 1, -5));
        assertEquals(1200, hotel.previewBill(41).getTotal());
    }

    @Test
    void checkoutFreesTheRoomAndCannotRepeat() {
        hotel.book(31, one(), 1);
        hotel.checkout(31);
        assertEquals(10, hotel.availability(RoomType.LUXURY_SINGLE));
        assertThrows(IllegalStateException.class, () -> hotel.checkout(31));
    }

    @Test
    void previewKeepsTheRoomBooked() {
        hotel.book(31, one(), 1);
        hotel.previewBill(31);
        assertTrue(hotel.find(31).isPresent());
    }

    @Test
    void changeListenersAreNotified() {
        int[] count = {0};
        hotel.addChangeListener(() -> count[0]++);
        hotel.book(1, two(), 1);
        hotel.orderFood(1, 1, 1);
        hotel.checkout(1);
        assertEquals(3, count[0]);
    }

    @Test
    void dataSurvivesARestart(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("data.ser");
        HotelService first = new HotelService(file);
        first.book(1, two(), 2);
        first.orderFood(1, 2, 4);

        HotelService second = new HotelService(file);
        second.load();
        assertTrue(second.find(1).isPresent());
        assertEquals(240, second.find(1).get().getFoodTotal());
        assertEquals(9, second.availability(RoomType.LUXURY_DOUBLE));
    }
}
