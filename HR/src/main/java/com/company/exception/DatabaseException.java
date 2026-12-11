package com.company.exception;

/**
 * Checked exception thrown when an operation on the database fails.
 * <p>
 * It wraps low-level {@link java.sql.SQLException}s so that the user interface
 * layer does not depend on JDBC and can show a friendly message instead.
 * </p>
 */
public class DatabaseException extends Exception {

    /**
     * Creates a new exception.
     *
     * @param message a user-friendly description of what failed
     * @param cause   the underlying exception (usually a {@code SQLException})
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new exception without an underlying cause.
     *
     * @param message a user-friendly description of what failed
     */
    public DatabaseException(String message) {
        super(message);
    }
}
