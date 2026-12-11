package com.company.model;

import com.company.exception.InvalidDataException;

/**
 * A task that belongs to a {@link Project} and is assigned to a technician.
 */
public class Task implements Describable {
    private int id;
    private String description;
    private String technician;
    private int percent;

    /**
     * Creates a task.
     *
     * @param description what has to be done (must not be blank)
     * @param technician  the name of the assigned technician (may be empty)
     * @param percent     completion percentage from 0 to 100
     * @throws InvalidDataException if the description is blank or the percent is out of range
     */
    public Task(String description, String technician, int percent) {
        setDescription(description);
        setTechnician(technician);
        setPercent(percent);
    }

    /** @return the database id (0 until saved) */
    public int getId() { return id; }

    /** @param id the database id */
    public void setId(int id) { this.id = id; }

    /** @return the task description */
    public String getDescription() { return description; }

    /**
     * Sets the description.
     *
     * @param description the new description (must not be blank)
     * @throws InvalidDataException if blank
     */
    public void setDescription(String description) {
        this.description = Validator.requireText(description, "Description");
    }

    /** @return the assigned technician name, never null */
    public String getTechnician() { return technician; }

    /** @param technician the technician name; null is stored as empty text */
    public void setTechnician(String technician) {
        this.technician = technician == null ? "" : technician.trim();
    }

    /** @return the completion percentage (0-100) */
    public int getPercent() { return percent; }

    /**
     * Sets the completion percentage.
     *
     * @param percent a value from 0 to 100
     * @throws InvalidDataException if the value is outside 0-100
     */
    public void setPercent(int percent) {
        if (percent < 0 || percent > 100) {
            throw new InvalidDataException("Percent must be between 0 and 100");
        }
        this.percent = percent;
    }

    @Override
    public String getSummary() {
        return description + " (" + percent + "%)";
    }

    @Override
    public String toString() { return getSummary(); }
}
