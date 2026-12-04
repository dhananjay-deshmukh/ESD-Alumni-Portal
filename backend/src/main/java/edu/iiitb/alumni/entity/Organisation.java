package edu.iiitb.alumni.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps to the {@code organisations} table.
 * Master list of companies/organisations that alumni can link work stints to.
 * Managed exclusively by the ADMIN role.
 */
@Entity
@Table(name = "organisations")
@Getter @Setter @NoArgsConstructor
public class Organisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
}
