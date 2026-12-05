package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.OrganisationRequest;
import edu.iiitb.alumni.dto.OrganisationResponse;
import edu.iiitb.alumni.entity.Organisation;
import edu.iiitb.alumni.exception.DuplicateResourceException;
import edu.iiitb.alumni.exception.ResourceInUseException;
import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.repository.AlumniOrganisationRepository;
import edu.iiitb.alumni.repository.OrganisationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganisationService {

    private final OrganisationRepository organisationRepository;
    private final AlumniOrganisationRepository stintRepository;

    @Transactional(readOnly = true)
    public List<OrganisationResponse> listAll() {
        return organisationRepository.findAllByOrderByNameAsc()
                .stream()
                .map(OrganisationResponse::from)
                .toList();
    }

    @Transactional
    public OrganisationResponse create(OrganisationRequest req) {
        String name = norm(req.getName());

        // Names must be unique (case-insensitive) in the master list
        if (organisationRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Organisation '" + name + "' already exists");
        }

        Organisation org = new Organisation();
        org.setName(name);
        org.setAddress(norm(req.getAddress()));
        organisationRepository.save(org);
        return OrganisationResponse.from(org);
    }

    @Transactional
    public OrganisationResponse update(Long id, OrganisationRequest req) {
        Organisation org = organisationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation", id));

        String name = norm(req.getName());

        // Check for duplicate name, but exclude the current row so it can be saved unchanged
        if (organisationRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Organisation '" + name + "' already exists");
        }

        // Dirty checking: Hibernate will flush the UPDATE at commit time
        org.setName(name);
        org.setAddress(norm(req.getAddress()));
        return OrganisationResponse.from(org);
    }

    @Transactional
    public void delete(Long id) {
        Organisation org = organisationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation", id));

        // Block deletion when alumni work-history rows still reference this organisation
        if (stintRepository.existsByOrganisation_Id(id)) {
            throw new ResourceInUseException(
                    "Cannot delete '" + org.getName() + "' because alumni have it in their work history");
        }

        organisationRepository.delete(org);
    }

    private static String norm(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
