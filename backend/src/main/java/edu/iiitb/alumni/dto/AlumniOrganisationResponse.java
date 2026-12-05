package edu.iiitb.alumni.dto;

import edu.iiitb.alumni.entity.AlumniOrganisation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** Returned by the get/add/update work-stint endpoints. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlumniOrganisationResponse {

    private Long id;
    private Long organisationId;
    private String organisationName;
    private String position;
    private LocalDate joiningDate;
    private LocalDate leavingDate;

    /** True when leavingDate is null, meaning the alumnus is currently employed here. */
    private boolean current;

    public static AlumniOrganisationResponse from(AlumniOrganisation ao) {
        return new AlumniOrganisationResponse(
                ao.getId(),
                ao.getOrganisation().getId(),
                ao.getOrganisation().getName(),
                ao.getPosition(),
                ao.getJoiningDate(),
                ao.getLeavingDate(),
                ao.getLeavingDate() == null
        );
    }
}
