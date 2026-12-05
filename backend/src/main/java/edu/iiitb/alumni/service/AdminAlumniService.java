package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.AlumniSummaryResponse;
import edu.iiitb.alumni.repository.AlumniRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAlumniService {

    private final AlumniRepository alumniRepository;

    /**
     * Full-text search over alumni for the admin list page.
     * Blank query is normalised to null so the repository returns all rows.
     */
    @Transactional(readOnly = true)
    public List<AlumniSummaryResponse> search(String q, Integer year) {
        // Blank string treated as "no filter" to match the repository's IS NULL check
        String normalised = (q == null || q.isBlank()) ? null : q.strip().toLowerCase();
        return alumniRepository.search(normalised, year)
                .stream()
                .map(AlumniSummaryResponse::from)
                .toList();
    }
}
