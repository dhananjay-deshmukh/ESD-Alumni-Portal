package edu.iiitb.alumni.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps to the {@code students} table.
 * Holds the institutional record of every student — the source-of-truth
 * for identity before they register on the alumni portal.
 */
@Entity
@Table(name = "students")
@Getter @Setter @NoArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String rollNumber;
    private String firstName;
    private String lastName;

    /** Institute-assigned e-mail; different from the Google login e-mail in {@link Alumni}. */
    private String email;

    /** Stored as INT in MySQL so Hibernate maps it to Integer (not the YEAR type). */
    private Integer graduationYear;
}
