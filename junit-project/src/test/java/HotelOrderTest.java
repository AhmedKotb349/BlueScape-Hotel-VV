import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** BlueScape M2: JUnit 5 tests for Hotel.order / Hotel.addFood / Food (CSE4301, Step 7). */
class HotelOrderTest {
    private PrintStream realOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp() {
        Hotel.hotel_ob = new holder();                       // fresh, empty hotel for every test
        realOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));            // capture what the methods print
        feed("");
    }

    @AfterEach
    void tearDown() { System.setOut(realOut); }

    private static void feed(String input) { Hotel.sc = new Scanner(new ByteArrayInputStream(input.getBytes())); }
    private String out() { return captured.toString().replace("\r", ""); }

    /** Put a guest in room slot rn of the given type. */
    private static Singleroom book(int type, int rn) {
        Singleroom r;
        if (type == 1 || type == 2) r = new Doubleroom("Ali", "0100", "M", "Sue", "0200", "F");
        else r = new Singleroom("Ali", "0100", "M");
        switch (type) {
            case 1: Hotel.hotel_ob.luxury_doublerrom[rn] = (Doubleroom) r; break;
            case 2: Hotel.hotel_ob.deluxe_doublerrom[rn] = (Doubleroom) r; break;
            case 3: Hotel.hotel_ob.luxury_singleerrom[rn] = r; break;
            default: Hotel.hotel_ob.deluxe_singleerrom[rn] = r; break;
        }
        return r;
    }

    // ---------- valid inputs ----------

    @Test
    void validOrderOneItemIsStoredWithItsPrice() {            // path 1,2,3,4,8,9,10,13
        Singleroom r = book(1, 0);
        feed("2\n3\nn\n");                                     // item 2 (pasta), quantity 3, then no more
        Hotel.order(0, 1);
        assertEquals(1, r.food.size());
        assertEquals(180.0f, r.food.get(0).price, 0.001f);
        assertTrue(out().contains("Do you want to order anything else"));
        assertFalse(out().contains("Cannot be done"));
    }

    @Test
    void answerYOrdersAgainAndUpperCaseYAlsoCounts() {         // loop: side trip 8,9,2,3,4,8
        Singleroom r = book(1, 0);
        feed("1\n1\ny\n4\n2\nY\n3\n1\nn\n");
        Hotel.order(0, 1);
        assertEquals(3, r.food.size());
        assertEquals(50.0f, r.food.get(0).price, 0.001f);
        assertEquals(60.0f, r.food.get(1).price, 0.001f);
        assertEquals(70.0f, r.food.get(2).price, 0.001f);
    }

    @Test
    void everyRoomTypeFeedsItsOwnList() {                      // switch cases 1..4 (nodes 4,5,6,7)
        for (int type = 1; type <= 4; type++) {
            Hotel.hotel_ob = new holder();
            Singleroom r = book(type, 0);
            Hotel.addFood(0, type, 4, 2);                      // coke x 2
            assertEquals(1, r.food.size());
            assertEquals(60.0f, r.food.get(0).price, 0.001f);
        }
    }

    @Test
    void addFoodOnlyTouchesTheMatchingRoomList() {             // no fall-through between cases
        Singleroom luxury = book(1, 0);
        Singleroom deluxe = book(2, 0);
        Hotel.addFood(0, 1, 1, 1);
        assertEquals(1, luxury.food.size());
        assertEquals(0, deluxe.food.size());
    }

    @Test
    void everyMenuItemHasItsPrice() {                          // item boundaries 1..4
        assertEquals(50.0f, new Food(1, 1).price, 0.001f);
        assertEquals(60.0f, new Food(2, 1).price, 0.001f);
        assertEquals(70.0f, new Food(3, 1).price, 0.001f);
        assertEquals(30.0f, new Food(4, 1).price, 0.001f);
    }

    // ---------- boundary values ----------

    @Test
    void answerUpperCaseNStopsTheLoop() {                      // exit edge for 'N'
        Singleroom r = book(1, 0);
        feed("1\n1\nN\n");
        Hotel.order(0, 1);
        assertEquals(1, r.food.size());
        assertFalse(out().contains("Cannot be done"));
    }

    @Test
    void answerLowerCaseYIsNeededToContinueAndOtherLettersStop() {
        Singleroom r = book(1, 0);
        feed("1\n1\nx\n1\n1\nn\n");                            // 'x' ends the loop; the rest is never read
        Hotel.order(0, 1);
        assertEquals(1, r.food.size());
    }

    @Test
    void quantityBoundaries() {                                 // 0, 1, 42,949,672 and 42,949,673 for item 1
        assertEquals(0.0f, new Food(1, 0).price, 0.001f);
        assertEquals(50.0f, new Food(1, 1).price, 0.001f);
        assertTrue(new Food(1, 42949672).price > 0);
        assertTrue(new Food(1, 42949673).price < 0);          // int overflow (defect D3)
    }

    @Test
    void negativeQuantityGivesNegativePrice() {                // semantic invalid (defect D2)
        assertEquals(-50.0f, new Food(1, -1).price, 0.001f);
    }

    @Test
    void itemOutsideTheMenuGivesPriceZero() {                  // items 0 and 5 (defect D1)
        assertEquals(0.0f, new Food(0, 3).price, 0.001f);
        assertEquals(0.0f, new Food(5, 3).price, 0.001f);
    }

    @Test
    void firstAndLastRoomSlotAreAccepted() {                    // room-array boundaries 0 and 9 (luxury double)
        Singleroom first = book(1, 0);
        Singleroom last = book(1, 9);
        assertDoesNotThrow(() -> Hotel.addFood(0, 1, 1, 1));
        assertDoesNotThrow(() -> Hotel.addFood(9, 1, 1, 1));
        assertEquals(1, first.food.size());
        assertEquals(1, last.food.size());
    }

    // ---------- invalid inputs and exceptions ----------

    @Test
    void emptyRoomThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Hotel.addFood(0, 1, 1, 1));
    }

    @Test
    void roomNumberOutsideTheArrayThrowsArrayIndexOutOfBounds() {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> Hotel.addFood(10, 1, 1, 1));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> Hotel.addFood(-1, 1, 1, 1));
    }

    @Test
    void orderOnEmptyRoomPrintsRoomNotBooked() {                // path 1,2,3,4,11,13
        feed("1\n1\nn\n");
        Hotel.order(0, 1);
        assertTrue(out().contains("Room not booked"));
        assertFalse(out().contains("Cannot be done"));
    }

    @Test
    void orderWithBadInputPrintsCannotBeDone() {                // paths ending in node 12
        book(1, 0);
        feed("abc\n");                                          // text where a number is expected
        Hotel.order(0, 1);
        assertTrue(out().contains("Cannot be done"));
        Hotel.hotel_ob = new holder();
        feed("");                                               // input runs out
        Hotel.order(0, 1);
        assertTrue(out().contains("Cannot be done"));
        feed("1\n1\nn\n");
        Hotel.order(99, 1);                                     // room number outside the array
        assertTrue(out().contains("Cannot be done"));
    }

    @Test
    void unknownRoomTypeStoresNothingButStillAsks() {           // missing default (defect D9), edge (3,8)
        Singleroom r = book(1, 0);
        feed("1\n1\nn\n");
        Hotel.order(0, 5);
        assertEquals(0, r.food.size());
        assertTrue(out().contains("Do you want to order anything else"));
        assertFalse(out().contains("Cannot be done"));
    }

    @Test
    void orderWorksForEveryRoomType() {                         // edges (3,4) (3,5) (3,6) (3,7) through order()
        for (int type = 1; type <= 4; type++) {
            Hotel.hotel_ob = new holder();
            Singleroom r = book(type, 0);
            feed("3\n2\nn\n");
            Hotel.order(0, type);
            assertEquals(1, r.food.size());
            assertEquals(140.0f, r.food.get(0).price, 0.001f);
        }
    }

    @Test
    void everyRoomTypeReportsEmptyRoomAndBadRoomNumber() {      // catch edges from nodes 4,5,6,7
        for (int type = 1; type <= 4; type++) {
            Hotel.hotel_ob = new holder();
            feed("1\n1\nn\n");
            Hotel.order(0, type);
            assertTrue(out().contains("Room not booked"));
            captured.reset();
            book(type, 0);
            feed("1\n1\nn\n");
            Hotel.order(99, type);
            assertTrue(out().contains("Cannot be done"));
            captured.reset();
        }
    }

    @Test
    void missingAnswerAfterTheOrderKeepsTheItemButPrintsCannotBeDone() {   // edge (8,12)
        Singleroom r = book(1, 0);
        feed("1\n1\n");                                        // no answer to "order anything else?"
        Hotel.order(0, 1);
        assertEquals(1, r.food.size());
        assertTrue(out().contains("Cannot be done"));
    }
}
