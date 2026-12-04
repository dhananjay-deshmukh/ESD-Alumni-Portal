package edu.iiitb.alumni.repository;

import edu.iiitb.alumni.entity.AlumniEducation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for the {@code alumni_education} table.
 */
public interface AlumniEducationRepository extends JpaRepository<AlumniEducation, Long> {

    /** Returns all education records for a given alumnus, newest degree first. */
    List<AlumniEducation> findByAlumni_IdOrderByPassingYearDesc(Long alumniId);

    /**
     * Ownership check: returns a record only when it belongs to the specified alumnus.
     * Prevents one alumnus from reading or modifying another's records.
     */
    Optional<AlumniEducation> findByIdAndAlumni_Id(Long id, Long alumniId);
}
