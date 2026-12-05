package edu.iiitb.alumni.exception;

/** Thrown when a request is structurally valid but violates a domain rule (maps to 400). */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
