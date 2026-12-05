package edu.iiitb.alumni.security;

/**
 * Abstraction for the authenticated caller's identity.
 * Services call {@link #email()} to identify the user without depending
 * on how authentication is implemented (header, JWT, etc.).
 */
public interface CurrentUser {

    /** Returns the authenticated user's e-mail; throws if no identity is present. */
    String email();
}
