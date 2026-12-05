package edu.iiitb.alumni.controller;

import edu.iiitb.alumni.dto.*;
import edu.iiitb.alumni.security.CurrentUser;
import edu.iiitb.alumni.service.AlumniEducationService;
import edu.iiitb.alumni.service.AlumniOrganisationService;
import edu.iiitb.alumni.service.AlumniProfileService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/alumni/me")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('ALUMNI')")
public class AlumniController {

    private final CurrentUser currentUser;
    private final AlumniProfileService profileService;
    private final AlumniEducationService educationService;
    private final AlumniOrganisationService orgService;

    // ── Profile ───────────────────────────────────────────────────────────────

    @Operation(summary = "Get the authenticated alumni's full profile")
    @GetMapping
    public ResponseEntity<AlumniProfileResponse> getProfile() {
        return ResponseEntity.ok(profileService.getProfile(currentUser.email()));
    }

    @Operation(summary = "Update contact details (phone, email, LinkedIn, city)")
    @PutMapping("/contact")
    public ResponseEntity<AlumniProfileResponse> updateContact(
            @Valid @RequestBody UpdateContactRequest req) {
        return ResponseEntity.ok(profileService.updateContact(currentUser.email(), req));
    }

    // ── Education ─────────────────────────────────────────────────────────────

    @Operation(summary = "List all education records for the authenticated alumni")
    @GetMapping("/educations")
    public ResponseEntity<List<EducationResponse>> listEducations() {
        return ResponseEntity.ok(educationService.list(currentUser.email()));
    }

    @Operation(summary = "Add a new education record")
    @PostMapping("/educations")
    public ResponseEntity<EducationResponse> addEducation(
            @Valid @RequestBody EducationRequest req) {
        EducationResponse body = educationService.add(currentUser.email(), req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(body.getId()).toUri();
        return ResponseEntity.created(location).body(body);
    }

    @Operation(summary = "Update an existing education record by ID")
    @PutMapping("/educations/{id}")
    public ResponseEntity<EducationResponse> updateEducation(
            @PathVariable @Positive Long id,
            @Valid @RequestBody EducationRequest req) {
        return ResponseEntity.ok(educationService.update(currentUser.email(), id, req));
    }

    @Operation(summary = "Delete an education record by ID")
    @DeleteMapping("/educations/{id}")
    public ResponseEntity<Void> deleteEducation(@PathVariable @Positive Long id) {
        educationService.delete(currentUser.email(), id);
        return ResponseEntity.noContent().build();
    }

    // ── Organisation stints ───────────────────────────────────────────────────

    @Operation(summary = "List all work-history stints for the authenticated alumni")
    @GetMapping("/organisations")
    public ResponseEntity<List<AlumniOrganisationResponse>> listOrganisations() {
        return ResponseEntity.ok(orgService.list(currentUser.email()));
    }

    @Operation(summary = "Add a new work-history stint")
    @PostMapping("/organisations")
    public ResponseEntity<AlumniOrganisationResponse> addOrganisation(
            @Valid @RequestBody AlumniOrganisationRequest req) {
        AlumniOrganisationResponse body = orgService.add(currentUser.email(), req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(body.getId()).toUri();
        return ResponseEntity.created(location).body(body);
    }

    @Operation(summary = "Update an existing work-history stint by ID")
    @PutMapping("/organisations/{id}")
    public ResponseEntity<AlumniOrganisationResponse> updateOrganisation(
            @PathVariable @Positive Long id,
            @Valid @RequestBody AlumniOrganisationRequest req) {
        return ResponseEntity.ok(orgService.update(currentUser.email(), id, req));
    }

    @Operation(summary = "Delete a work-history stint by ID")
    @DeleteMapping("/organisations/{id}")
    public ResponseEntity<Void> deleteOrganisation(@PathVariable @Positive Long id) {
        orgService.delete(currentUser.email(), id);
        return ResponseEntity.noContent().build();
    }
}
