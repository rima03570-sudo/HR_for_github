package com.company.model;

/**
 * A field technician who installs cameras and cables.
 * Extends {@link Person} with a specialty.
 */
public class Technician extends Person {
    private String specialty;

    /**
     * Creates a technician.
     *
     * @param name      the full name (must not be blank)
     * @param phone     the phone number
     * @param specialty the area of work, e.g. cameras, cables or networks
     */
    public Technician(String name, String phone, String specialty) {
        super(name, phone);
        setSpecialty(specialty);
    }

    @Override
    public String getRole() { return "Technician"; }

    /** @return the specialty, never null */
    public String getSpecialty() { return specialty; }

    /** @param specialty the new specialty; null is stored as empty text */
    public void setSpecialty(String specialty) {
        this.specialty = specialty == null ? "" : specialty.trim();
    }

    @Override
    public String getSummary() {
        return super.getSummary() + (specialty.isEmpty() ? "" : " - " + specialty);
    }
}
