package edu.iiitb.alumni.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps to the {@code alumni} table.
 * One-to-one with {@link Student}: every alumnus must be a student,
 * but not every student has completed alumni portal registration.
 */
@Entity
@Table(name = "alumni")
@Getter @Setter @NoArgsConstructor
public class Alumni {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The student this alumni record belongs to.
     * Owning side of the one-to-one relationship; {@code student_id} is the FK column.
     * Unidirectional — no back-reference on {@link Student}.
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    /** Google login e-mail used for OAuth2 authentication; unique across all alumni. */
    private String email;

    private String contactNumber;
    private String secondaryEmail;
    private String secondaryContactNumber;
}
