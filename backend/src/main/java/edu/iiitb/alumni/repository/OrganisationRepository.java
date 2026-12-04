package edu.iiitb.alumni.repository;

import edu.iiitb.alumni.entity.Organisation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for the {@code organisations} table.
 */
public interface OrganisationRepository extends JpaRepository<Organisation, Long> {

    /** Returns the full master list sorted alphabetically for dropdowns. */
    List<Organisation> findAllByOrderByNameAsc();

    /** Used when creating an organisation to enforce the unique-name constraint at the service layer. */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Used when renaming an organisation: checks for a duplicate name while
     * excluding the row being updated (idNot) so renaming to the same name passes.
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
