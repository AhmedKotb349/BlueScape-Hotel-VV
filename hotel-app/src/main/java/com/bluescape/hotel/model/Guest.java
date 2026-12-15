package com.bluescape.hotel.model;

import java.io.Serializable;

/** A hotel guest. The constructor validates the data so an invalid guest can never be stored. */
public final class Guest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String contact;
    private final String gender;

    public Guest(String name, String contact, String gender) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest name is required");
        }
        if (contact == null || !contact.trim().matches("\\+?[0-9]{7,15}")) {
            throw new IllegalArgumentException("Contact number must have 7 to 15 digits");
        }
        if (gender == null || gender.trim().isEmpty()) {
            throw new IllegalArgumentException("Gender is required");
        }
        this.name = name.trim();
        this.contact = contact.trim();
        this.gender = gender.trim();
    }

    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getGender() { return gender; }

    @Override
    public String toString() { return name + " (" + contact + ")"; }
}
