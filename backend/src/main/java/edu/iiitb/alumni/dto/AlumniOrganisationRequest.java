package edu.iiitb.alumni.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** Received by the add/update work-stint endpoints. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlumniOrganisationRequest {

    @NotNull(message = "Organisation is required")
    @Positive(message = "Organisation id must be a positive number")
    private Long organisationId;

    @NotBlank(message = "Position is required")
    @Size(max = 100, message = "Position must not exceed 100 characters")
    private String position;

    @NotNull(message = "Joining date is required")
    @PastOrPresent(message = "Joining date cannot be in the future")
    private LocalDate joiningDate;

    /** Null means the alumnus is currently working here. */
    @PastOrPresent(message = "Leaving date cannot be in the future")
    private LocalDate leavingDate;

    /**
     * Cross-field check: leaving date must not be before joining date.
     * Returns true when either date is null so that @NotNull / optional handling runs first.
     */
    @AssertTrue(message = "Leaving date cannot be before joining date")
    @JsonIgnore
    public boolean isDateOrderValid() {
        if (joiningDate == null || leavingDate == null) {
            return true;
        }
        return !leavingDate.isBefore(joiningDate);
    }
}
