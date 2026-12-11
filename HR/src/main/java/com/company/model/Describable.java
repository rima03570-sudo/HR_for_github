package com.company.model;

/**
 * Contract for any entity that can describe itself in one short line.
 * <p>
 * It is implemented by otherwise unrelated classes ({@link Equipment},
 * {@link Project}, {@link Task} and {@link Person}) so they can be handled
 * uniformly, for example when printing reports.
 * </p>
 */
public interface Describable {

    /**
     * Returns a short human-readable summary of this object.
     *
     * @return a one-line description
     */
    String getSummary();
}
