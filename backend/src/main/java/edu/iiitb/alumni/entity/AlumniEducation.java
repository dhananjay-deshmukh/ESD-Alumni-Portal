package edu.iiitb.alumni.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps to the {@code alumni_education} table.
 * One alumnus can have many education records (B.E., M.Tech., etc.).
 * Deletion cascades at the database level when the parent {@link Alumni} row is removed.
 */
@Entity
@Table(name = "alumni_education")
@Getter @Setter @NoArgsConstructor
public class AlumniEducation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The alumnus who holds this degree.
     * Many education rows → one alumnus (many-to-one, unidirectional).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alumni_id", nullable = false)
    private Alumni alumni;

    private String degree;
    private String collegeName;
    private String address;

    /** Stored as INT in MySQL so Hibernate maps it to Integer. */
    private Integer joiningYear;

    /** Stored as INT in MySQL so Hibernate maps it to Integer. */
    private Integer passingYear;
}
