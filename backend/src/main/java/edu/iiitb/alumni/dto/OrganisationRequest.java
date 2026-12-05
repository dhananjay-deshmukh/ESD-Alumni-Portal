package edu.iiitb.alumni.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Received by the admin create/update organisation endpoints. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrganisationRequest {

    @NotBlank(message = "Organisation name is required")
    @Size(max = 150, message = "Organisation name must not exceed 150 characters")
    private String name;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;
}
