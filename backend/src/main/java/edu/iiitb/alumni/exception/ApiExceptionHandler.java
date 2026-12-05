package edu.iiitb.alumni.exception;

import edu.iiitb.alumni.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private ApiError error(HttpStatus status, String message, HttpServletRequest req) {
        ApiError err = new ApiError();
        err.setTimestamp(LocalDateTime.now());
        err.setStatus(status.value());
        err.setError(status.getReasonPhrase());
        err.setMessage(message);
        err.setPath(req.getRequestURI());
        return err;
    }

    // -------------------------------------------------------------------------
    // 400 — validation
    // -------------------------------------------------------------------------

    /**
     * Handles @Valid failures on @RequestBody DTOs.
     * Builds a fieldErrors map for every violation so the frontend can annotate
     * individual inputs. Global errors (e.g. @AssertTrue cross-field checks) are
     * keyed by their property name derived from the validation code, e.g.
     * isYearOrderValid() → "yearOrderValid".
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex,
                                                      HttpServletRequest req) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }

        // Global errors from class-level constraints (@AssertTrue methods).
        // codes[1] is "AssertTrue.yearOrderValid" → extract the part after the last dot.
        for (ObjectError ge : ex.getBindingResult().getGlobalErrors()) {
            String[] codes = ge.getCodes();
            if (codes != null && codes.length > 1) {
                String code = codes[1];
                String key = code.contains(".") ? code.substring(code.lastIndexOf('.') + 1) : code;
                fieldErrors.putIfAbsent(key, ge.getDefaultMessage());
            }
        }

        // message = first violation in insertion order (field: msg, or just msg for globals)
        String message = "Validation failed";
        if (!ex.getBindingResult().getFieldErrors().isEmpty()) {
            FieldError first = ex.getBindingResult().getFieldErrors().get(0);
            message = first.getField() + ": " + first.getDefaultMessage();
        } else if (!ex.getBindingResult().getGlobalErrors().isEmpty()) {
            message = ex.getBindingResult().getGlobalErrors().get(0).getDefaultMessage();
        }

        ApiError err = error(HttpStatus.BAD_REQUEST, message, req);
        err.setFieldErrors(fieldErrors);
        return ResponseEntity.badRequest().body(err);
    }

    /** Handles @Validated violations on @PathVariable / @RequestParam method parameters. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex,
                                                               HttpServletRequest req) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(cv -> {
            String path = cv.getPropertyPath().toString();
            // path is like "methodName.paramName"; keep only the last segment
            String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
            fieldErrors.putIfAbsent(field, cv.getMessage());
        });
        String message = fieldErrors.isEmpty()
                ? "Validation failed"
                : fieldErrors.values().iterator().next();
        ApiError err = error(HttpStatus.BAD_REQUEST, message, req);
        err.setFieldErrors(fieldErrors);
        return ResponseEntity.badRequest().body(err);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class,
                        MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> handleMalformed(Exception ex, HttpServletRequest req) {
        return ResponseEntity.badRequest()
                .body(error(HttpStatus.BAD_REQUEST, "Malformed request", req));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiError> handleMissingHeader(MissingRequestHeaderException ex,
                                                         HttpServletRequest req) {
        return ResponseEntity.badRequest()
                .body(error(HttpStatus.BAD_REQUEST, ex.getMessage(), req));
    }

    // -------------------------------------------------------------------------
    // 415 — unsupported media type
    // -------------------------------------------------------------------------

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex,
                                                                HttpServletRequest req) {
        String msg = "Unsupported media type. Expected: application/json";
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, msg, req));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex,
                                                        HttpServletRequest req) {
        return ResponseEntity.badRequest()
                .body(error(HttpStatus.BAD_REQUEST, ex.getMessage(), req));
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> handleBusinessRule(BusinessRuleException ex,
                                                        HttpServletRequest req) {
        return ResponseEntity.badRequest()
                .body(error(HttpStatus.BAD_REQUEST, ex.getMessage(), req));
    }

    // -------------------------------------------------------------------------
    // 404
    // -------------------------------------------------------------------------

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResource(NoResourceFoundException ex,
                                                      HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error(HttpStatus.NOT_FOUND, ex.getMessage(), req));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFound(ResourceNotFoundException ex,
                                                            HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error(HttpStatus.NOT_FOUND, ex.getMessage(), req));
    }

    // -------------------------------------------------------------------------
    // 405
    // -------------------------------------------------------------------------

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                              HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(error(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), req));
    }

    // -------------------------------------------------------------------------
    // 409
    // -------------------------------------------------------------------------

    @ExceptionHandler({DuplicateResourceException.class, ResourceInUseException.class})
    public ResponseEntity<ApiError> handleConflict(RuntimeException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error(HttpStatus.CONFLICT, ex.getMessage(), req));
    }

    /** DB-level unique/FK violations; logs root cause but never leaks SQL to the client. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex,
                                                         HttpServletRequest req) {
        log.error("Data integrity violation at {}: {}", req.getRequestURI(),
                ex.getMostSpecificCause().getMessage(), ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error(HttpStatus.CONFLICT, "The request conflicts with existing data", req));
    }

    // -------------------------------------------------------------------------
    // 500 — serialisation failure + catch-all
    // -------------------------------------------------------------------------

    @ExceptionHandler(HttpMessageNotWritableException.class)
    public ResponseEntity<ApiError> handleNotWritable(HttpMessageNotWritableException ex,
                                                       HttpServletRequest req) {
        log.error("Response serialisation failure at {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.internalServerError()
                .body(error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong", req));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAll(Exception ex, HttpServletRequest req) {
        log.error("Unhandled exception at {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.internalServerError()
                .body(error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong", req));
    }
}
