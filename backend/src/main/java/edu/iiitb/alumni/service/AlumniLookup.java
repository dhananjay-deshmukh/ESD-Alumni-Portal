package edu.iiitb.alumni.service;

import edu.iiitb.alumni.entity.Alumni;
import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.repository.AlumniRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Shared helper used by the alumni-facing services to load an {@link Alumni}
 * by e-mail, throwing a 404 when the address is not registered.
 */
@Component
@RequiredArgsConstructor
class AlumniLookup {

    private final AlumniRepository alumniRepository;

    /** Finds an alumnus by e-mail (case-insensitive) or throws {@code ResourceNotFoundException}. */
    Alumni require(String email) {
        return alumniRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni", email));
    }
}
