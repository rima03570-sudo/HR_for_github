package com.company.model;

import com.company.exception.InvalidDataException;

/**
 * Small helper with static checks used by the model classes
 * to reject invalid data with an {@link InvalidDataException}.
 */
final class Validator {

    private Validator() { }

    /**
     * Ensures a text value is not null or blank.
     *
     * @param value the text to check
     * @param field the field name used in the error message
     * @return the trimmed text
     * @throws InvalidDataException if the text is null or blank
     */
    static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidDataException(field + " must not be empty");
        }
        return value.trim();
    }

    /**
     * Ensures a number is not negative.
     *
     * @param value the number to check
     * @param field the field name used in the error message
     * @throws InvalidDataException if the number is negative
     */
    static void requireNonNegative(double value, String field) {
        if (value < 0) {
            throw new InvalidDataException(field + " must not be negative");
        }
    }
}
