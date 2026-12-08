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
     * Overlap check on create: returns true if the new stint [joiningDate, leavingDate]
     * overlaps any existing stint across all organisations for this alumnus.
     * Two intervals overlap when: existingStart <= newEnd AND newStart <= existingEnd
     * (null leavingDate = unbounded / still current).
     */
    @Query("""
            SELECT COUNT(ao) > 0 FROM AlumniOrganisation ao
            WHERE ao.alumni.id = :alumniId
            AND (:leavingDate IS NULL OR ao.joiningDate <= :leavingDate)
            AND (ao.leavingDate IS NULL OR :joiningDate <= ao.leavingDate)
            """)
    boolean existsOverlappingStint(
            @Param("alumniId") Long alumniId,
            @Param("joiningDate") LocalDate joiningDate,
            @Param("leavingDate") LocalDate leavingDate);

    /**
     * Overlap check on update: same as above but excludes the row being edited.
     */
    @Query("""
            SELECT COUNT(ao) > 0 FROM AlumniOrganisation ao
            WHERE ao.alumni.id = :alumniId
            AND ao.id <> :excludeId
            AND (:leavingDate IS NULL OR ao.joiningDate <= :leavingDate)
            AND (ao.leavingDate IS NULL OR :joiningDate <= ao.leavingDate)
            """)
    boolean existsOverlappingStintExcluding(
            @Param("alumniId") Long alumniId,
            @Param("joiningDate") LocalDate joiningDate,
            @Param("leavingDate") LocalDate leavingDate,
            @Param("excludeId") Long excludeId);
}
