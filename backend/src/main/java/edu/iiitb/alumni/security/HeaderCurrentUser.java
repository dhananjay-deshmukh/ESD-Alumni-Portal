package edu.iiitb.alumni.security;

// TEMPORARY — this implementation reads the caller's identity from a plain HTTP header
// so we can test every endpoint in Swagger before Google OIDC is wired up.
// It is replaced by a Google-token-based implementation in the security module.

import edu.iiitb.alumni.exception.UnauthenticatedException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

@Component
@RequestScope
@RequiredArgsConstructor
public class HeaderCurrentUser implements CurrentUser {

    private final HttpServletRequest request;

    @Override
    public String email() {
        String header = request.getHeader("X-User-Email");
        if (header == null || header.isBlank()) {
            throw new UnauthenticatedException("Login required");
        }
        return header.strip();
    }
}
