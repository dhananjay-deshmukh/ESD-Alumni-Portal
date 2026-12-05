package edu.iiitb.alumni.exception;

/** Thrown when a delete is blocked because other records still reference the target. */
public class ResourceInUseException extends RuntimeException {

    public ResourceInUseException(String message) {
        super(message);
    }
}
