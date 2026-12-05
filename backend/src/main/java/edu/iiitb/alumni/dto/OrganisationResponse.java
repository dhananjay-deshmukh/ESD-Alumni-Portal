package edu.iiitb.alumni.dto;

import edu.iiitb.alumni.entity.Organisation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Returned by the organisation list and admin CRUD endpoints. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrganisationResponse {

    private Long id;
    private String name;
    private String address;

    public static OrganisationResponse from(Organisation o) {
        return new OrganisationResponse(o.getId(), o.getName(), o.getAddress());
    }
}
