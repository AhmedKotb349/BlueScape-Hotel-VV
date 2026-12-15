package com.bluescape.hotel.model;

/** Food menu of the hotel (items 1 to 4). */
public enum MenuItem {
    SANDWICH(1, "Sandwich", 50),
    PASTA(2, "Pasta", 60),
    NOODLES(3, "Noodles", 70),
    COKE(4, "Coke", 30);

    private final int code;
    private final String label;
    private final int unitPrice;

    MenuItem(int code, String label, int unitPrice) {
        this.code = code;
        this.label = label;
        this.unitPrice = unitPrice;
    }

    public int getCode() { return code; }
    public String getLabel() { return label; }
    public int getUnitPrice() { return unitPrice; }

    public static MenuItem fromCode(int code) {
        for (MenuItem m : values()) {
            if (m.code == code) {
                return m;
            }
        }
        throw new IllegalArgumentException("Invalid menu item: " + code + " (valid items are 1 to 4)");
    }

    @Override
    public String toString() { return label + " (" + unitPrice + ")"; }
}
