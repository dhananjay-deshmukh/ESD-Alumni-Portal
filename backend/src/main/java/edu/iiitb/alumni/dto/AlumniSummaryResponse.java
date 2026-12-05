package edu.iiitb.alumni.dto;

import edu.iiitb.alumni.entity.Alumni;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Returned by the admin alumni-search endpoint; one row per alumnus in the results list. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlumniSummaryResponse {

    private Long id;
    private String rollNumber;
    private String fullName;
    private String email;
    private Integer graduationYear;
    private String contactNumber;

    /** Callers must ensure {@code a.getStudent()} is initialised before calling this. */
    public static AlumniSummaryResponse from(Alumni a) {
        String lastName = a.getStudent().getLastName();
        String fullName = a.getStudent().getFirstName()
                + (lastName != null && !lastName.isBlank() ? " " + lastName : "");
        return new AlumniSummaryResponse(
                a.getId(),
                a.getStudent().getRollNumber(),
                fullName,
                a.getEmail(),
                a.getStudent().getGraduationYear(),
                a.getContactNumber()
        );
    }
}
