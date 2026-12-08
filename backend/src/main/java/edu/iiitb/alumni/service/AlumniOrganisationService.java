package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.AlumniOrganisationRequest;
import edu.iiitb.alumni.dto.AlumniOrganisationResponse;
import edu.iiitb.alumni.entity.Alumni;
import edu.iiitb.alumni.entity.AlumniOrganisation;
import edu.iiitb.alumni.entity.Organisation;
import edu.iiitb.alumni.exception.DuplicateResourceException;
import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.repository.AlumniOrganisationRepository;
import edu.iiitb.alumni.repository.OrganisationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlumniOrganisationService {

    private final AlumniLookup lookup;
    private final AlumniOrganisationRepository stintRepository;
    private final OrganisationRepository organisationRepository;

    @Transactional(readOnly = true)
    public List<AlumniOrganisationResponse> list(String email) {
        Alumni a = lookup.require(email);
        return stintRepository.findAllForAlumni(a.getId())
                .stream()
                .map(AlumniOrganisationResponse::from)
                .toList();
    }

    @Transactional
    public AlumniOrganisationResponse add(String email, AlumniOrganisationRequest req) {
        Alumni a = lookup.require(email);
        Organisation org = requireOrganisation(req.getOrganisationId());

        if (stintRepository.existsByAlumni_IdAndOrganisation_IdAndJoiningDate(
                a.getId(), org.getId(), req.getJoiningDate())) {
            throw new DuplicateResourceException(
                    "You have already added " + org.getName() + " with this joining date");
        }

        if (req.getLeavingDate() == null &&
                stintRepository.existsByAlumni_IdAndLeavingDateIsNull(a.getId())) {
            throw new DuplicateResourceException(
                    "You already have a current work stint. End it before adding another.");
        }

        AlumniOrganisation stint = new AlumniOrganisation();
        stint.setAlumni(a);
        stint.setOrganisation(org);
        applyRequest(stint, org, req);
        stintRepository.save(stint);
        return AlumniOrganisationResponse.from(stint);
    }

    @Transactional
    public AlumniOrganisationResponse update(String email, Long id, AlumniOrganisationRequest req) {
        Alumni a = lookup.require(email);
        // 404 for wrong owner: don't reveal another alumnus's record exists
        AlumniOrganisation stint = stintRepository.findByIdAndAlumni_Id(id, a.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Organisation stint", id));

        Organisation org = requireOrganisation(req.getOrganisationId());

        // Duplicate check on update excludes the current row (IdNot)
        if (stintRepository.existsByAlumni_IdAndOrganisation_IdAndJoiningDateAndIdNot(
                a.getId(), org.getId(), req.getJoiningDate(), id)) {
            throw new DuplicateResourceException(
                    "You have already added " + org.getName() + " with this joining date");
        }

        if (req.getLeavingDate() == null &&
                stintRepository.existsByAlumni_IdAndLeavingDateIsNullAndIdNot(a.getId(), id)) {
            throw new DuplicateResourceException(
                    "You already have a current work stint. End it before marking another as current.");
        }

        // Dirty checking: Hibernate will flush the UPDATE at commit time
        applyRequest(stint, org, req);
        return AlumniOrganisationResponse.from(stint);
    }

    @Transactional
    public void delete(String email, Long id) {
        Alumni a = lookup.require(email);
        AlumniOrganisation stint = stintRepository.findByIdAndAlumni_Id(id, a.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Organisation stint", id));
        stintRepository.delete(stint);
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private Organisation requireOrganisation(Long id) {
        return organisationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation", id));
    }

    private void applyRequest(AlumniOrganisation stint, Organisation org, AlumniOrganisationRequest req) {
        stint.setOrganisation(org);
        stint.setPosition(req.getPosition().trim());
        stint.setJoiningDate(req.getJoiningDate());
        stint.setLeavingDate(req.getLeavingDate());
    }
}
