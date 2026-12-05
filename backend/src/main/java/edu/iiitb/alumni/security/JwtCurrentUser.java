package edu.iiitb.alumni.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Reads the authenticated user's email from the security context.
 * The name on the {@link JwtAuthenticationToken} is set to the lower-cased email
 * by {@link RoleConverter}, so it matches the value stored in the database.
 */
@Component
public class JwtCurrentUser implements CurrentUser {

    @Override
    public String email() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getName();
        }
        // Unreachable when @PreAuthorize("hasRole('ALUMNI')") guards the caller
        throw new IllegalStateException("No authenticated JWT user in security context");
    }
}
