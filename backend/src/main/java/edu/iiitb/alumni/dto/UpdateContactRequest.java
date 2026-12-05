package edu.iiitb.alumni.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Received by the alumni contact-info update endpoint. Primary login email is not editable here. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateContactRequest {

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$",
             message = "Contact number must be a valid 10-digit Indian mobile number")
    private String contactNumber;

    /** Optional; null is accepted. */
    @Email(message = "Secondary email must be a valid email address")
    @Size(max = 100, message = "Secondary email must not exceed 100 characters")
    private String secondaryEmail;

    /** Optional; null and empty string are both accepted. */
    @Pattern(regexp = "^$|^[6-9][0-9]{9}$",
             message = "Contact number must be a valid 10-digit Indian mobile number")
    private String secondaryContactNumber;
}
