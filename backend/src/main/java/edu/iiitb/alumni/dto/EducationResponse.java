package edu.iiitb.alumni.dto;

import edu.iiitb.alumni.entity.AlumniEducation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Returned by the get/add/update education record endpoints. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EducationResponse {

    private Long id;
    private String degree;
    private String collegeName;
    private String address;
    private Integer joiningYear;
    private Integer passingYear;

    public static EducationResponse from(AlumniEducation e) {
        return new EducationResponse(
                e.getId(),
                e.getDegree(),
                e.getCollegeName(),
                e.getAddress(),
                e.getJoiningYear(),
                e.getPassingYear()
        );
    }
}
