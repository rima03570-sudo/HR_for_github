package com.company.model;

import com.company.exception.InvalidDataException;

/**
 * Abstract base class for all equipment kept in stock.
 * <p>
 * Subclasses such as {@link Camera} and {@link Cable} must implement
 * {@link #getCategory()} and may override {@link #getSummary()}.
 * </p>
 */
public abstract class Equipment implements Describable {
    private int id;
    private String name;
    private int quantity;
    private double price;

    /**
     * Creates an equipment item.
     *
     * @param name     the item name (must not be blank)
     * @param quantity the quantity in stock (must not be negative)
     * @param price    the unit price (must not be negative)
     * @throws InvalidDataException if any value is invalid
     */
    public Equipment(String name, int quantity, double price) {
        setName(name);
        setQuantity(quantity);
        setPrice(price);
    }

    /**
     * Returns the category of this equipment.
     *
     * @return the category name, e.g. {@code "Camera"}
     */
    public abstract String getCategory();

    /**
     * Returns the sub-type of this equipment (e.g. Dome camera, Cat6 cable).
     *
     * @return the type text, never null
     */
    public abstract String getType();

    /**
     * Returns the category-specific extra detail, stored in one database column
     * (resolution for a camera, length in meters for a cable).
     *
     * @return the extra detail as text
     */
    public abstract String getExtraInfo();

    /**
     * Returns the total value of the stock of this item.
     *
     * @return quantity multiplied by unit price
     */
    public double getTotalValue() { return quantity * price; }

    /** @return the database id (0 until saved) */
    public int getId() { return id; }

    /** @param id the database id */
    public void setId(int id) { this.id = id; }

    /** @return the item name */
    public String getName() { return name; }

    /**
     * Sets the name.
     *
     * @param name the new name (must not be blank)
     * @throws InvalidDataException if the name is blank
     */
    public void setName(String name) { this.name = Validator.requireText(name, "Name"); }

    /** @return the quantity in stock */
    public int getQuantity() { return quantity; }

    /**
     * Sets the quantity.
     *
     * @param q the new quantity (must not be negative)
     * @throws InvalidDataException if the quantity is negative
     */
    public void setQuantity(int q) {
        Validator.requireNonNegative(q, "Quantity");
        this.quantity = q;
    }

    /** @return the unit price */
    public double getPrice() { return price; }

    /**
     * Sets the unit price.
     *
     * @param price the new price (must not be negative)
     * @throws InvalidDataException if the price is negative
     */
    public void setPrice(double price) {
        Validator.requireNonNegative(price, "Price");
        this.price = price;
    }

    @Override
    public String getSummary() {
        return getCategory() + ": " + name + " x" + quantity;
    }

    @Override
    public String toString() { return getSummary(); }
}
