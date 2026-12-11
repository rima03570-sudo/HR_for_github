package com.company.exception;

/**
 * Unchecked exception thrown when a model object is given invalid data,
 * for example a blank name, a negative price or a percentage outside 0-100.
 */
public class InvalidDataException extends RuntimeException {

    /**
     * Creates a new exception.
     *
     * @param message the reason the data was rejected
     */
    public InvalidDataException(String message) {
        super(message);
    }
}
