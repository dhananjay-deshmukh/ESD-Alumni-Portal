package edu.iiitb.alumni.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pure unit tests for request DTO validation rules.
 * No Spring context — uses the Jakarta Validator directly.
 */
class RequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setup() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    // =========================================================================
    // UpdateContactRequest
    // =========================================================================

    @Test
    void contact_valid_passes() {
        var req = new UpdateContactRequest("9876543210", null, null);
        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void contact_blankNumber_fails() {
        var req = new UpdateContactRequest("", null, null);
        assertViolationOn(validator.validate(req), "contactNumber");
    }

    @Test
    void contact_invalidPattern_fails() {
        // must start with 6-9
        var req = new UpdateContactRequest("1234567890", null, null);
        assertViolationOn(validator.validate(req), "contactNumber");
    }

    @Test
    void contact_invalidSecondaryEmail_fails() {
        var req = new UpdateContactRequest("9876543210", "not-an-email", null);
        assertViolationOn(validator.validate(req), "secondaryEmail");
    }

    @Test
    void contact_validSecondaryEmail_passes() {
        var req = new UpdateContactRequest("9876543210", "other@example.com", null);
        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void contact_emptySecondaryContact_passes() {
        // ^$|^[6-9]... allows empty string
        var req = new UpdateContactRequest("9876543210", null, "");
        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void contact_nullSecondaryContact_passes() {
        // @Pattern skips null values by Bean Validation spec
        var req = new UpdateContactRequest("9876543210", null, null);
        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void contact_invalidSecondaryContact_fails() {
        var req = new UpdateContactRequest("9876543210", null, "123");
        assertViolationOn(validator.validate(req), "secondaryContactNumber");
    }

    // =========================================================================
    // EducationRequest
    // =========================================================================

    @Test
    void education_valid_passes() {
        var req = new EducationRequest("B.Tech. CSE", "IIIT Bangalore", null, 2019, 2023);
        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void education_blankDegree_fails() {
        var req = new EducationRequest("", "IIIT Bangalore", null, 2019, 2023);
        assertViolationOn(validator.validate(req), "degree");
    }

    @Test
    void education_blankCollegeName_fails() {
        var req = new EducationRequest("B.Tech.", "", null, 2019, 2023);
        assertViolationOn(validator.validate(req), "collegeName");
    }

    @Test
    void education_passingBeforeJoining_fails() {
        var req = new EducationRequest("B.Tech.", "IIIT", null, 2020, 2019);
        Set<ConstraintViolation<EducationRequest>> violations = validator.validate(req);
        // isYearOrderValid fires; check at least one violation for the cross-field rule
        assertThat(violations).anyMatch(v -> v.getMessage()
                .equals("Passing year cannot be before joining year"));
    }

    @Test
    void education_sameJoiningAndPassingYear_passes() {
        var req = new EducationRequest("B.Tech.", "IIIT", null, 2023, 2023);
        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void education_nullJoiningYear_reportedByNotNull_notCrossField() {
        var req = new EducationRequest("B.Tech.", "IIIT", null, null, 2023);
        Set<ConstraintViolation<EducationRequest>> violations = validator.validate(req);
        // @NotNull fires; isYearOrderValid must return true (passthrough) so no double-error
        assertViolationOn(violations, "joiningYear");
        assertThat(violations).noneMatch(v ->
                v.getMessage().equals("Passing year cannot be before joining year"));
    }

    @Test
    void education_yearBelowMin_fails() {
        var req = new EducationRequest("B.Tech.", "IIIT", null, 1900, 2023);
        assertViolationOn(validator.validate(req), "joiningYear");
    }

    @Test
    void education_yearAboveMax_fails() {
        var req = new EducationRequest("B.Tech.", "IIIT", null, 2019, 2200);
        assertViolationOn(validator.validate(req), "passingYear");
    }

    // =========================================================================
    // AlumniOrganisationRequest
    // =========================================================================

    @Test
    void orgRequest_valid_passes() {
        var req = new AlumniOrganisationRequest(1L, "Engineer", LocalDate.now(), null);
        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void orgRequest_nullOrgId_fails() {
        var req = new AlumniOrganisationRequest(null, "Engineer", LocalDate.now(), null);
        assertViolationOn(validator.validate(req), "organisationId");
    }

    @Test
    void orgRequest_negativeOrgId_fails() {
        var req = new AlumniOrganisationRequest(-1L, "Engineer", LocalDate.now(), null);
        assertViolationOn(validator.validate(req), "organisationId");
    }

    @Test
    void orgRequest_blankPosition_fails() {
        var req = new AlumniOrganisationRequest(1L, "", LocalDate.now(), null);
        assertViolationOn(validator.validate(req), "position");
    }

    @Test
    void orgRequest_futureJoiningDate_fails() {
        var req = new AlumniOrganisationRequest(1L, "Engineer", LocalDate.now().plusDays(1), null);
        assertViolationOn(validator.validate(req), "joiningDate");
    }

    @Test
    void orgRequest_leavingBeforeJoining_fails() {
        LocalDate joining = LocalDate.of(2023, 1, 1);
        LocalDate leaving = LocalDate.of(2022, 12, 31);
        var req = new AlumniOrganisationRequest(1L, "Engineer", joining, leaving);
        assertThat(validator.validate(req)).anyMatch(v ->
                v.getMessage().equals("Leaving date cannot be before joining date"));
    }

    @Test
    void orgRequest_leavingEqualsJoining_passes() {
        LocalDate date = LocalDate.of(2023, 6, 1);
        var req = new AlumniOrganisationRequest(1L, "Engineer", date, date);
        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void orgRequest_nullLeavingDate_passes() {
        var req = new AlumniOrganisationRequest(1L, "Engineer", LocalDate.now(), null);
        assertThat(validator.validate(req)).isEmpty();
    }

    // =========================================================================
    // OrganisationRequest
    // =========================================================================

    @Test
    void organisation_valid_passes() {
        var req = new OrganisationRequest("Infosys", "Bengaluru");
        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void organisation_blankName_fails() {
        var req = new OrganisationRequest("", "Bengaluru");
        assertViolationOn(validator.validate(req), "name");
    }

    @Test
    void organisation_nameTooLong_fails() {
        var req = new OrganisationRequest("A".repeat(151), null);
        assertViolationOn(validator.validate(req), "name");
    }

    @Test
    void organisation_addressTooLong_fails() {
        var req = new OrganisationRequest("Infosys", "X".repeat(256));
        assertViolationOn(validator.validate(req), "address");
    }

    @Test
    void organisation_nullAddress_passes() {
        var req = new OrganisationRequest("Infosys", null);
        assertThat(validator.validate(req)).isEmpty();
    }

    // =========================================================================
    // Helper
    // =========================================================================

    private <T> void assertViolationOn(Set<ConstraintViolation<T>> violations, String field) {
        assertThat(violations)
                .as("Expected a violation on field '%s'", field)
                .anyMatch(v -> v.getPropertyPath().toString().equals(field));
    }
}
