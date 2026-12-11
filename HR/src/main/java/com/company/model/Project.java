package com.company.model;

import java.util.ArrayList;
import java.util.List;

/**
 * An installation project made of several {@link Task}s.
 * Its progress is the average progress of its tasks.
 */
public class Project implements Describable {
    private int id;
    private String name;
    private String location;
    private List<Task> tasks = new ArrayList<>();

    /**
     * Creates a project.
     *
     * @param name     the project name (must not be blank)
     * @param location the site location (may be empty)
     * @throws com.company.exception.InvalidDataException if the name is blank
     */
    public Project(String name, String location) {
        setName(name);
        setLocation(location);
    }

    /**
     * Adds a task to this project.
     *
     * @param t the task to add (ignored if null)
     */
    public void addTask(Task t) { if (t != null) tasks.add(t); }

    /**
     * Calculates the project progress.
     *
     * @return the average percentage of all tasks, or 0 if there are no tasks
     */
    public double getProgress() {
        if (tasks.isEmpty()) return 0;
        double sum = 0;
        for (Task t : tasks) sum += t.getPercent();
        return sum / tasks.size();
    }

    /** @return the progress rounded and formatted like {@code "75%"} */
    public String getProgressText() {
        return Math.round(getProgress()) + "%";
    }

    /** @return the database id (0 until saved) */
    public int getId() { return id; }

    /** @param id the database id */
    public void setId(int id) { this.id = id; }

    /** @return the project name */
    public String getName() { return name; }

    /**
     * Sets the name.
     *
     * @param name the new name (must not be blank)
     * @throws com.company.exception.InvalidDataException if blank
     */
    public void setName(String name) { this.name = Validator.requireText(name, "Project name"); }

    /** @return the site location, never null */
    public String getLocation() { return location; }

    /** @param location the new location; null is stored as empty text */
    public void setLocation(String location) {
        this.location = location == null ? "" : location.trim();
    }

    /** @return the list of tasks of this project */
    public List<Task> getTasks() { return tasks; }

    /** @param tasks the new task list; null clears the tasks */
    public void setTasks(List<Task> tasks) {
        this.tasks = tasks == null ? new ArrayList<>() : new ArrayList<>(tasks);
    }

    @Override
    public String getSummary() {
        return name + " - " + location + " (" + getProgressText() + ")";
    }

    @Override
    public String toString() { return getSummary(); }
}
