package com.company.model;

import com.company.exception.InvalidDataException;

/**
 * A network or power cable. Adds a cable type (e.g. Cat6) and a length in meters.
 */
public class Cable extends Equipment {
    private String type;
    private double lengthMeters;

    /**
     * Creates a cable.
     *
     * @param name         the item name
     * @param qty          the quantity in stock
     * @param price        the unit price
     * @param type         the cable type, e.g. Cat6
     * @param lengthMeters the length in meters (must not be negative)
     * @throws InvalidDataException if the length is negative
     */
    public Cable(String name, int qty, double price,
                 String type, double lengthMeters) {
        super(name, qty, price);
        setType(type);
        setLengthMeters(lengthMeters);
    }

    @Override
    public String getCategory() { return "Cable"; }

    @Override
    public String getType() { return type; }

    @Override
    public String getExtraInfo() { return String.valueOf(lengthMeters); }

    /** @param type the new type; null is stored as empty text */
    public void setType(String type) { this.type = type == null ? "" : type.trim(); }

    /** @return the length in meters */
    public double getLengthMeters() { return lengthMeters; }

    /**
     * Sets the length.
     *
     * @param lengthMeters the new length in meters (must not be negative)
     * @throws InvalidDataException if the length is negative
     */
    public void setLengthMeters(double lengthMeters) {
        Validator.requireNonNegative(lengthMeters, "Length");
        this.lengthMeters = lengthMeters;
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " [" + type + ", " + lengthMeters + " m]";
    }
}
