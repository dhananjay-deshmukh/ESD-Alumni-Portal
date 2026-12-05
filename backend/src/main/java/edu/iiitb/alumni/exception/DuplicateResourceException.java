package edu.iiitb.alumni.exception;

/** Thrown when a create/update would violate a uniqueness rule (e.g. duplicate org name). */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
