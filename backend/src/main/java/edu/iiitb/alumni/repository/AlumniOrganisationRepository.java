package edu.iiitb.alumni.repository;

import edu.iiitb.alumni.entity.AlumniOrganisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for the {@code alumni_organisation} table.
 */
public interface AlumniOrganisationRepository extends JpaRepository<AlumniOrganisation, Long> {

    /**
     * Returns all work stints for a given alumnus, most recent first.
     * JOIN FETCH loads the organisation in the same query so callers can access
     * the name without triggering a second SELECT (N+1 prevention).
     */
    @Query("""
            SELECT ao FROM AlumniOrganisation ao
            JOIN FETCH ao.organisation
            WHERE ao.alumni.id = :alumniId
            ORDER BY ao.joiningDate DESC
            """)
    List<AlumniOrganisation> findAllForAlumni(@Param("alumniId") Long alumniId);

    /**
     * Ownership check: returns a work stint only when it belongs to the specified alumnus.
     * Prevents one alumnus from modifying another's records.
     */
    Optional<AlumniOrganisation> findByIdAndAlumni_Id(Long id, Long alumniId);

    /**
     * Prevents deleting an organisation that has at least one work stint referencing it.
     * (The DB also enforces this with ON DELETE RESTRICT; this check gives a nicer error.)
     */
    boolean existsByOrganisation_Id(Long organisationId);

    /**
     * Duplicate stint check on create: same person, same company, same joining date.
     * Mirrors the {@code uk_alumni_org_stint} unique constraint in the database.
     */
    boolean existsByAlumni_IdAndOrganisation_IdAndJoiningDate(
            Long alumniId, Long organisationId, LocalDate joiningDate);

    /**
     * Duplicate stint check on update: same as above but excludes the row being edited.
     */
    boolean existsByAlumni_IdAndOrganisation_IdAndJoiningDateAndIdNot(
            Long alumniId, Long organisationId, LocalDate joiningDate, Long id);

    /** Returns true if the alumnus already has an active (current) stint. */
    boolean existsByAlumni_IdAndLeavingDateIsNull(Long alumniId);

    /** Same check on update: excludes the row being edited. */
    boolean existsByAlumni_IdAndLeavingDateIsNullAndIdNot(Long alumniId, Long id);
}
