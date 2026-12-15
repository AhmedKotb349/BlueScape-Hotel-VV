package com.bluescape.hotel.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A booked room: guests, number of nights and the food ordered so far. */
public final class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int roomNumber;
    private final RoomType type;
    private final List<Guest> guests;
    private final int nights;
    private final LocalDate checkIn;
    private final List<FoodOrder> orders = new ArrayList<>();

    public Booking(int roomNumber, RoomType type, List<Guest> guests, int nights, LocalDate checkIn) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.guests = new ArrayList<>(guests);
        this.nights = nights;
        this.checkIn = checkIn;
    }

    public int getRoomNumber() { return roomNumber; }
    public RoomType getType() { return type; }
    public List<Guest> getGuests() { return Collections.unmodifiableList(guests); }
    public int getNights() { return nights; }
    public LocalDate getCheckIn() { return checkIn; }
    public List<FoodOrder> getOrders() { return Collections.unmodifiableList(orders); }
    public Guest getMainGuest() { return guests.get(0); }

    public void addOrder(FoodOrder order) { orders.add(order); }

    public long getFoodTotal() {
        long sum = 0;
        for (FoodOrder o : orders) {
            sum += o.getPrice();
        }
        return sum;
    }

    public long getRoomCharge() { return (long) type.getRatePerNight() * nights; }
}
