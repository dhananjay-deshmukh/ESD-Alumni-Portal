package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.EducationRequest;
import edu.iiitb.alumni.dto.EducationResponse;
import edu.iiitb.alumni.entity.Alumni;
import edu.iiitb.alumni.entity.AlumniEducation;
import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.repository.AlumniEducationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlumniEducationService {

    private final AlumniLookup lookup;
    private final AlumniEducationRepository educationRepository;

    @Transactional(readOnly = true)
    public List<EducationResponse> list(String email) {
        Alumni a = lookup.require(email);
        return educationRepository.findByAlumni_IdOrderByPassingYearDesc(a.getId())
                .stream()
                .map(EducationResponse::from)
                .toList();
    }

    @Transactional
    public EducationResponse add(String email, EducationRequest req) {
        Alumni a = lookup.require(email);
        AlumniEducation edu = new AlumniEducation();
        edu.setAlumni(a);
        applyRequest(edu, req);
        educationRepository.save(edu);
        return EducationResponse.from(edu);
    }

    @Transactional
    public EducationResponse update(String email, Long id, EducationRequest req) {
        Alumni a = lookup.require(email);
        // 404 regardless of whether the id belongs to another alumnus: we must not
        // reveal that another person's record exists (don't expose 403 vs 404).
        AlumniEducation edu = educationRepository.findByIdAndAlumni_Id(id, a.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Education record", id));
        // Dirty checking: Hibernate will flush the UPDATE at commit time
        applyRequest(edu, req);
        return EducationResponse.from(edu);
    }

    @Transactional
    public void delete(String email, Long id) {
        Alumni a = lookup.require(email);
        AlumniEducation edu = educationRepository.findByIdAndAlumni_Id(id, a.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Education record", id));
        educationRepository.delete(edu);
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private void applyRequest(AlumniEducation edu, EducationRequest req) {
        edu.setDegree(norm(req.getDegree()));
        edu.setCollegeName(norm(req.getCollegeName()));
        edu.setAddress(norm(req.getAddress()));
        edu.setJoiningYear(req.getJoiningYear());
        edu.setPassingYear(req.getPassingYear());
    }

    private static String norm(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
