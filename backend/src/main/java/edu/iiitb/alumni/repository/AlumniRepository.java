package edu.iiitb.alumni.repository;

import edu.iiitb.alumni.entity.Alumni;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository for the {@code alumni} table.
 */
public interface AlumniRepository extends JpaRepository<Alumni, Long> {

    /** Used by the security layer to load an alumnus from their Google login e-mail. */
    Optional<Alumni> findByEmailIgnoreCase(String email);

    /** Quick existence check — avoids loading the full entity. */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Admin search: filters by a free-text query and/or graduation year.
     * JOIN FETCH loads the student in the same query so callers can access
     * names without triggering a second SELECT (N+1 prevention).
     * Either parameter may be null to skip that filter.
     */
    @Query("""
            SELECT a FROM Alumni a
            JOIN FETCH a.student s
            WHERE (:q IS NULL
                   OR LOWER(s.firstName)  LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(s.lastName)   LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(a.email)      LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:year IS NULL OR s.graduationYear = :year)
            ORDER BY s.firstName ASC
            """)
    List<Alumni> search(@Param("q") String q, @Param("year") Integer year);

    /**
     * Loads a single alumnus with the student already fetched.
     * Used wherever the response needs both alumni and student fields.
     */
    @Query("SELECT a FROM Alumni a JOIN FETCH a.student WHERE a.id = :id")
    Optional<Alumni> findWithStudentById(@Param("id") Long id);
}
