package edu.iiitb.alumni.exception;

/** Thrown by service methods when a requested entity does not exist in the database. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " with id " + id + " not found");
    }
}
