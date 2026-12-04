package edu.iiitb.alumni.repository;

import edu.iiitb.alumni.entity.AdminUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for the {@code admin_users} table.
 */
public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    /** Used by the security layer to check whether a Google login e-mail has ADMIN role. */
    boolean existsByEmailIgnoreCase(String email);

    /** Loads the full admin record by their Google login e-mail. */
    Optional<AdminUser> findByEmailIgnoreCase(String email);
}
