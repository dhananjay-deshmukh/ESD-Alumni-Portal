package edu.iiitb.alumni.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.iiitb.alumni.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Writes machine-readable {@link ApiError} JSON instead of Spring Security's default
 * HTML error pages so the React frontend receives a consistent error envelope.
 */
@Component
@RequiredArgsConstructor
public class JsonAuthHandlers {

    private final ObjectMapper objectMapper;

    public AuthenticationEntryPoint entryPoint() {
        return this::handleUnauthenticated;
    }

    public AccessDeniedHandler deniedHandler() {
        return this::handleAccessDenied;
    }

    private void handleUnauthenticated(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException ex) throws IOException {
        writeError(response, HttpStatus.UNAUTHORIZED,
                "Login required or session expired", request);
    }

    private void handleAccessDenied(HttpServletRequest request, HttpServletResponse response,
                                     AccessDeniedException ex) throws IOException {
        writeError(response, HttpStatus.FORBIDDEN,
                "You do not have permission to access this resource", request);
    }

    private void writeError(HttpServletResponse response, HttpStatus status,
                             String message, HttpServletRequest request) throws IOException {
        ApiError error = new ApiError();
        error.setTimestamp(LocalDateTime.now());
        error.setStatus(status.value());
        error.setError(status.getReasonPhrase());
        error.setMessage(message);
        error.setPath(request.getRequestURI());

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), error);
    }
}
