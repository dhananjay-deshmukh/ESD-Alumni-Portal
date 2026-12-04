package edu.iiitb.alumni.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps to the {@code admin_users} table.
 * Accounts with the ADMIN role; {@code email} must match the Google login identity.
 */
@Entity
@Table(name = "admin_users")
@Getter @Setter @NoArgsConstructor
public class AdminUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Google login e-mail; used by the security layer to grant ADMIN role. */
    private String email;

    private String name;
}
