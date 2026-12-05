package edu.iiitb.alumni.dto;

import edu.iiitb.alumni.entity.Alumni;
import edu.iiitb.alumni.entity.AlumniEducation;
import edu.iiitb.alumni.entity.AlumniOrganisation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Returned by the alumni profile endpoint; aggregates contact info, education, and work history. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlumniProfileResponse {

    private Long id;
    private String rollNumber;
    private String firstName;
    private String lastName;
    private Integer graduationYear;
    private String email;
    private String contactNumber;
    private String secondaryEmail;
    private String secondaryContactNumber;
    private List<EducationResponse> educations;
    private List<AlumniOrganisationResponse> organisations;

    /**
     * Builds the full profile from the alumni row plus its already-loaded child lists.
     * Callers must ensure {@code a.getStudent()} is initialised before calling this.
     */
    public static AlumniProfileResponse from(Alumni a,
                                              List<AlumniEducation> eds,
                                              List<AlumniOrganisation> orgs) {
        return new AlumniProfileResponse(
                a.getId(),
                a.getStudent().getRollNumber(),
                a.getStudent().getFirstName(),
                a.getStudent().getLastName(),
                a.getStudent().getGraduationYear(),
                a.getEmail(),
                a.getContactNumber(),
                a.getSecondaryEmail(),
                a.getSecondaryContactNumber(),
                eds.stream().map(EducationResponse::from).toList(),
                orgs.stream().map(AlumniOrganisationResponse::from).toList()
        );
    }
}
