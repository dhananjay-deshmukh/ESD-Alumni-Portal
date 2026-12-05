package edu.iiitb.alumni.controller;

import edu.iiitb.alumni.dto.*;
import edu.iiitb.alumni.security.CurrentUser;
import edu.iiitb.alumni.service.AlumniEducationService;
import edu.iiitb.alumni.service.AlumniOrganisationService;
import edu.iiitb.alumni.service.AlumniProfileService;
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

    @GetMapping
    public ResponseEntity<AlumniProfileResponse> getProfile() {
        return ResponseEntity.ok(profileService.getProfile(currentUser.email()));
    }

    @PutMapping("/contact")
    public ResponseEntity<AlumniProfileResponse> updateContact(
            @Valid @RequestBody UpdateContactRequest req) {
        return ResponseEntity.ok(profileService.updateContact(currentUser.email(), req));
    }

    // ── Education ─────────────────────────────────────────────────────────────

    @GetMapping("/educations")
    public ResponseEntity<List<EducationResponse>> listEducations() {
        return ResponseEntity.ok(educationService.list(currentUser.email()));
    }

    @PostMapping("/educations")
    public ResponseEntity<EducationResponse> addEducation(
            @Valid @RequestBody EducationRequest req) {
        EducationResponse body = educationService.add(currentUser.email(), req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(body.getId()).toUri();
        return ResponseEntity.created(location).body(body);
    }

    @PutMapping("/educations/{id}")
    public ResponseEntity<EducationResponse> updateEducation(
            @PathVariable @Positive Long id,
            @Valid @RequestBody EducationRequest req) {
        return ResponseEntity.ok(educationService.update(currentUser.email(), id, req));
    }

    @DeleteMapping("/educations/{id}")
    public ResponseEntity<Void> deleteEducation(@PathVariable @Positive Long id) {
        educationService.delete(currentUser.email(), id);
        return ResponseEntity.noContent().build();
    }

    // ── Organisation stints ───────────────────────────────────────────────────

    @GetMapping("/organisations")
    public ResponseEntity<List<AlumniOrganisationResponse>> listOrganisations() {
        return ResponseEntity.ok(orgService.list(currentUser.email()));
    }

    @PostMapping("/organisations")
    public ResponseEntity<AlumniOrganisationResponse> addOrganisation(
            @Valid @RequestBody AlumniOrganisationRequest req) {
        AlumniOrganisationResponse body = orgService.add(currentUser.email(), req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(body.getId()).toUri();
        return ResponseEntity.created(location).body(body);
    }

    @PutMapping("/organisations/{id}")
    public ResponseEntity<AlumniOrganisationResponse> updateOrganisation(
            @PathVariable @Positive Long id,
            @Valid @RequestBody AlumniOrganisationRequest req) {
        return ResponseEntity.ok(orgService.update(currentUser.email(), id, req));
    }

    @DeleteMapping("/organisations/{id}")
    public ResponseEntity<Void> deleteOrganisation(@PathVariable @Positive Long id) {
        orgService.delete(currentUser.email(), id);
        return ResponseEntity.noContent().build();
    }
}
