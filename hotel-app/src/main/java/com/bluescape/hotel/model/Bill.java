package com.bluescape.hotel.model;

import java.util.List;

/** The final account printed at checkout. */
public final class Bill {
    private final Booking booking;
    private final long roomCharge;
    private final long foodTotal;
    private final long total;

    public Bill(Booking booking) {
        this.booking = booking;
        this.roomCharge = booking.getRoomCharge();
        this.foodTotal = booking.getFoodTotal();
        this.total = roomCharge + foodTotal;
    }

    public Booking getBooking() { return booking; }
    public long getRoomCharge() { return roomCharge; }
    public long getFoodTotal() { return foodTotal; }
    public long getTotal() { return total; }

    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("BlueScape Hotel - Bill\n");
        sb.append("==============================\n");
        sb.append("Room        : ").append(booking.getRoomNumber()).append(" (").append(booking.getType()).append(")\n");
        sb.append("Guest       : ").append(booking.getMainGuest().getName()).append('\n');
        sb.append("Nights      : ").append(booking.getNights()).append('\n');
        sb.append("Room charge : ").append(booking.getType().getRatePerNight())
          .append(" x ").append(booking.getNights()).append(" = ").append(roomCharge).append("\n\n");
        sb.append("Food charges\n------------------------------\n");
        List<FoodOrder> orders = booking.getOrders();
        if (orders.isEmpty()) {
            sb.append("(no food ordered)\n");
        } else {
            sb.append(String.format("%-12s%-10s%s%n", "Item", "Quantity", "Price"));
            for (FoodOrder o : orders) {
                sb.append(String.format("%-12s%-10d%d%n", o.getItem().getLabel(), o.getQuantity(), o.getPrice()));
            }
        }
        sb.append("------------------------------\n");
        sb.append("Food total  : ").append(foodTotal).append('\n');
        sb.append("TOTAL       : ").append(total).append('\n');
        return sb.toString();
    }
}
