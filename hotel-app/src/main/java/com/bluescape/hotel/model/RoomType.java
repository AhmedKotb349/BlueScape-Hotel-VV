package com.bluescape.hotel.model;

/** The four room types of the hotel. Room numbers follow the original system: 1-10, 11-30, 31-40, 41-60. */
public enum RoomType {
    LUXURY_DOUBLE(1, "Luxury Double Room", 4000, 10, 1, "1 double bed", true),
    DELUXE_DOUBLE(2, "Deluxe Double Room", 3000, 20, 11, "1 double bed", false),
    LUXURY_SINGLE(3, "Luxury Single Room", 2200, 10, 31, "1 single bed", true),
    DELUXE_SINGLE(4, "Deluxe Single Room", 1200, 20, 41, "1 single bed", false);

    private final int code;
    private final String label;
    private final int ratePerNight;
    private final int roomCount;
    private final int firstRoomNumber;
    private final String beds;
    private final boolean airConditioned;

    RoomType(int code, String label, int ratePerNight, int roomCount, int firstRoomNumber,
             String beds, boolean airConditioned) {
        this.code = code;
        this.label = label;
        this.ratePerNight = ratePerNight;
        this.roomCount = roomCount;
        this.firstRoomNumber = firstRoomNumber;
        this.beds = beds;
        this.airConditioned = airConditioned;
    }

    public int getCode() { return code; }
    public String getLabel() { return label; }
    public int getRatePerNight() { return ratePerNight; }
    public int getRoomCount() { return roomCount; }
    public int getFirstRoomNumber() { return firstRoomNumber; }
    public int getLastRoomNumber() { return firstRoomNumber + roomCount - 1; }
    public String getBeds() { return beds; }
    public boolean isAirConditioned() { return airConditioned; }
    public boolean isDouble() { return this == LUXURY_DOUBLE || this == DELUXE_DOUBLE; }
    public int getGuestCount() { return isDouble() ? 2 : 1; }

    public boolean contains(int roomNumber) {
        return roomNumber >= firstRoomNumber && roomNumber <= getLastRoomNumber();
    }

    /** Text shown in the "Rooms" tab (same facts as the original features() method). */
    public String describe() {
        return "Beds: " + beds
                + "\nAir conditioning: " + (airConditioned ? "Yes" : "No")
                + "\nFree breakfast: Yes"
                + "\nCharge per night: " + ratePerNight
                + "\nRoom numbers: " + firstRoomNumber + " - " + getLastRoomNumber();
    }

    public static RoomType fromCode(int code) {
        for (RoomType t : values()) {
            if (t.code == code) {
                return t;
            }
        }
        throw new IllegalArgumentException("Invalid room type: " + code);
    }

    public static RoomType fromRoomNumber(int roomNumber) {
        for (RoomType t : values()) {
            if (t.contains(roomNumber)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Room " + roomNumber + " does not exist (valid rooms are 1 to 60)");
    }

    @Override
    public String toString() { return label; }
}
