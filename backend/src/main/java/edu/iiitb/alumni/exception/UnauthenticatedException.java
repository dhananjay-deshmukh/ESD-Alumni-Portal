package edu.iiitb.alumni.exception;

/** Thrown when a request arrives with no valid identity (maps to 401). */
public class UnauthenticatedException extends RuntimeException {

    public UnauthenticatedException(String message) {
        super(message);
    }
}
