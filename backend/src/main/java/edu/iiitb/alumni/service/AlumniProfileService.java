package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.AlumniProfileResponse;
import edu.iiitb.alumni.dto.UpdateContactRequest;
import edu.iiitb.alumni.entity.Alumni;
import edu.iiitb.alumni.exception.BusinessRuleException;
import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.repository.AlumniEducationRepository;
import edu.iiitb.alumni.repository.AlumniOrganisationRepository;
import edu.iiitb.alumni.repository.AlumniRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlumniProfileService {

    private final AlumniLookup lookup;
    private final AlumniRepository alumniRepository;
    private final AlumniEducationRepository educationRepository;
    private final AlumniOrganisationRepository orgRepository;

    @Transactional(readOnly = true)
    public AlumniProfileResponse getProfile(String email) {
        Alumni a = lookup.require(email);
        return buildResponse(a);
    }

    /** Used by the admin view — 404 when the id is not in the database. */
    @Transactional(readOnly = true)
    public AlumniProfileResponse getProfileById(Long alumniId) {
        Alumni a = alumniRepository.findWithStudentById(alumniId)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni", alumniId));
        return buildResponse(a);
    }

    @Transactional
    public AlumniProfileResponse updateContact(String email, UpdateContactRequest req) {
        Alumni a = lookup.require(email);

        String contactNumber = norm(req.getContactNumber());
        String secondaryEmail = normEmail(req.getSecondaryEmail());
        String secondaryContact = norm(req.getSecondaryContactNumber());

        // The login e-mail cannot be used as a secondary e-mail
        if (secondaryEmail != null && secondaryEmail.equalsIgnoreCase(a.getEmail())) {
            throw new BusinessRuleException("Secondary email cannot be the same as your login email");
        }
        // Both contact fields must differ
        if (secondaryContact != null && secondaryContact.equals(contactNumber)) {
            throw new BusinessRuleException("Secondary contact number cannot be the same as the primary contact number");
        }

        // Dirty checking: Hibernate detects these field changes and issues an UPDATE at commit time — no explicit save() needed.
        a.setContactNumber(contactNumber);
        a.setSecondaryEmail(secondaryEmail);
        a.setSecondaryContactNumber(secondaryContact);

        return buildResponse(a);
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private AlumniProfileResponse buildResponse(Alumni a) {
        var eds = educationRepository.findByAlumni_IdOrderByPassingYearDesc(a.getId());
        var orgs = orgRepository.findAllForAlumni(a.getId());
        return AlumniProfileResponse.from(a, eds, orgs);
    }

    private static String norm(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static String normEmail(String s) {
        String t = norm(s);
        return t == null ? null : t.toLowerCase();
    }
}
