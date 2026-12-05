package edu.iiitb.alumni.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Received by the add/update education record endpoints. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EducationRequest {

    @NotBlank(message = "Degree is required")
    @Size(max = 100, message = "Degree must not exceed 100 characters")
    private String degree;

    @NotBlank(message = "College name is required")
    @Size(max = 150, message = "College name must not exceed 150 characters")
    private String collegeName;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @NotNull(message = "Joining year is required")
    @Min(value = 1950, message = "Joining year must be 1950 or later")
    @Max(value = 2100, message = "Joining year must be 2100 or earlier")
    private Integer joiningYear;

    @NotNull(message = "Passing year is required")
    @Min(value = 1950, message = "Passing year must be 1950 or later")
    @Max(value = 2100, message = "Passing year must be 2100 or earlier")
    private Integer passingYear;

    /**
     * Cross-field check: passing year must not be before joining year.
     * Returns true when either year is null so that @NotNull handles the missing-value case.
     */
    @AssertTrue(message = "Passing year cannot be before joining year")
    @JsonIgnore
    public boolean isYearOrderValid() {
        if (joiningYear == null || passingYear == null) {
            return true;
        }
        return passingYear >= joiningYear;
    }
}
