package com.bluescape.hotel.service;

import com.bluescape.hotel.model.Bill;
import com.bluescape.hotel.model.Booking;
import com.bluescape.hotel.model.FoodOrder;
import com.bluescape.hotel.model.Guest;
import com.bluescape.hotel.model.MenuItem;
import com.bluescape.hotel.model.RoomType;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * All the business rules of the hotel, with no user interface code, so every rule can be unit-tested.
 * It replaces the four repeated blocks of the original Main.java with one table keyed by room number.
 */
public class HotelService {

    public static final int MIN_NIGHTS = 1;
    public static final int MAX_NIGHTS = 365;

    private final Map<Integer, Booking> bookings = new TreeMap<>();
    private final Path store;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    /** @param store file used to keep the bookings between runs, or null to keep them in memory only */
    public HotelService(Path store) {
        this.store = store;
    }

    public void addChangeListener(Runnable listener) { listeners.add(listener); }

    private void fireChanged() {
        for (Runnable r : listeners) {
            r.run();
        }
    }

    // ---------- queries ----------

    /** Free room numbers of one type, in ascending order. */
    public synchronized List<Integer> availableRooms(RoomType type) {
        List<Integer> free = new ArrayList<>();
        for (int n = type.getFirstRoomNumber(); n <= type.getLastRoomNumber(); n++) {
            if (!bookings.containsKey(n)) {
                free.add(n);
            }
        }
        return free;
    }

    public synchronized int availability(RoomType type) {
        return availableRooms(type).size();
    }

    public synchronized Optional<Booking> find(int roomNumber) {
        return Optional.ofNullable(bookings.get(roomNumber));
    }

    public synchronized Collection<Booking> allBookings() {
        return new ArrayList<>(bookings.values());
    }

    // ---------- commands ----------

    /** Books a room. Double rooms need two guests, single rooms one. */
    public synchronized Booking book(int roomNumber, List<Guest> guests, int nights) {
        RoomType type = RoomType.fromRoomNumber(roomNumber);
        if (bookings.containsKey(roomNumber)) {
            throw new IllegalStateException("Room " + roomNumber + " is not available");
        }
        if (guests == null || guests.size() != type.getGuestCount()) {
            throw new IllegalArgumentException(type + " needs exactly " + type.getGuestCount() + " guest(s)");
        }
        if (nights < MIN_NIGHTS || nights > MAX_NIGHTS) {
            throw new IllegalArgumentException("Nights must be between " + MIN_NIGHTS + " and " + MAX_NIGHTS);
        }
        Booking b = new Booking(roomNumber, type, guests, nights, LocalDate.now());
        bookings.put(roomNumber, b);
        persist();
        fireChanged();
        return b;
    }

    /** Adds food to the account of a booked room. */
    public synchronized FoodOrder orderFood(int roomNumber, int itemCode, int quantity) {
        RoomType.fromRoomNumber(roomNumber);
        Booking b = bookings.get(roomNumber);
        if (b == null) {
            throw new IllegalStateException("Room " + roomNumber + " is not booked");
        }
        FoodOrder order = new FoodOrder(MenuItem.fromCode(itemCode), quantity);
        b.addOrder(order);
        persist();
        fireChanged();
        return order;
    }

    /** The bill as it stands now; the room stays booked. */
    public synchronized Bill previewBill(int roomNumber) {
        Booking b = bookings.get(roomNumber);
        if (b == null) {
            throw new IllegalStateException("Room " + roomNumber + " is empty already");
        }
        return new Bill(b);
    }

    /** Checks the guest out: returns the final bill and frees the room. */
    public synchronized Bill checkout(int roomNumber) {
        Bill bill = previewBill(roomNumber);
        bookings.remove(roomNumber);
        persist();
        fireChanged();
        return bill;
    }

    // ---------- storage ----------

    private void persist() {
        try {
            save();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the hotel data", e);
        }
    }

    public synchronized void save() throws IOException {
        if (store == null) {
            return;
        }
        if (store.getParent() != null) {
            Files.createDirectories(store.getParent());
        }
        try (OutputStream out = Files.newOutputStream(store);
             ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(new ArrayList<>(bookings.values()));
        }
    }

    @SuppressWarnings("unchecked")
    public synchronized void load() throws IOException {
        if (store == null || !Files.exists(store)) {
            return;
        }
        try (InputStream in = Files.newInputStream(store);
             ObjectInputStream ois = new ObjectInputStream(in)) {
            List<Booking> list = (List<Booking>) ois.readObject();
            bookings.clear();
            for (Booking b : list) {
                bookings.put(b.getRoomNumber(), b);
            }
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("The data file has an unknown format", e);
        }
        fireChanged();
    }
}
