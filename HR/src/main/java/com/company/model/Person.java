package com.company.model;

/**
 * Abstract base class for every person stored in the system.
 * <p>
 * It holds the attributes shared by all people (id, name and phone) and forces
 * each subclass to say what its role is through {@link #getRole()}.
 * </p>
 */
public abstract class Person implements Describable {
    private int id;
    private String name;
    private String phone;

    /**
     * Creates a person.
     *
     * @param name  the full name (must not be blank)
     * @param phone the phone number (may be empty)
     */
    protected Person(String name, String phone) {
        setName(name);
        setPhone(phone);
    }

    /**
     * Returns the role of this person inside the company.
     *
     * @return the role name, e.g. {@code "Technician"}
     */
    public abstract String getRole();

    /** @return the database id (0 until saved) */
    public int getId() { return id; }

    /** @param id the database id */
    public void setId(int id) { this.id = id; }

    /** @return the full name */
    public String getName() { return name; }

    /**
     * Sets the name.
     *
     * @param name the new name (must not be blank)
     * @throws com.company.exception.InvalidDataException if the name is blank
     */
    public void setName(String name) { this.name = Validator.requireText(name, "Name"); }

    /** @return the phone number, never null */
    public String getPhone() { return phone; }

    /** @param phone the new phone number; null is stored as empty text */
    public void setPhone(String phone) { this.phone = phone == null ? "" : phone.trim(); }

    @Override
    public String getSummary() {
        return getRole() + ": " + name + (phone.isEmpty() ? "" : " (" + phone + ")");
    }

    @Override
    public String toString() { return getSummary(); }
}
