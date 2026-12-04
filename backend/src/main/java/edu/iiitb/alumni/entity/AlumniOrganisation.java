package edu.iiitb.alumni.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Maps to the {@code alumni_organisation} table.
 * Records each individual work stint an alumnus has had at an organisation.
 * A null {@code leavingDate} means the alumnus is currently employed there.
 * Deletion cascades at the database level when the parent {@link Alumni} row is removed.
 */
@Entity
@Table(name = "alumni_organisation")
@Getter @Setter @NoArgsConstructor
public class AlumniOrganisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The alumnus who worked/works at this organisation.
     * Many stints → one alumnus (many-to-one, unidirectional).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alumni_id", nullable = false)
    private Alumni alumni;

    /**
     * The organisation for this work stint.
     * Many stints can reference the same organisation.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organisation_id", nullable = false)
    private Organisation organisation;

    private String position;
    private LocalDate joiningDate;

    /** Null means the alumnus is currently working here. */
    private LocalDate leavingDate;
}
