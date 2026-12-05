package edu.iiitb.alumni.controller;

import edu.iiitb.alumni.dto.AlumniProfileResponse;
import edu.iiitb.alumni.dto.AlumniSummaryResponse;
import edu.iiitb.alumni.dto.OrganisationRequest;
import edu.iiitb.alumni.dto.OrganisationResponse;
import edu.iiitb.alumni.service.AdminAlumniService;
import edu.iiitb.alumni.service.AlumniProfileService;
import edu.iiitb.alumni.service.OrganisationService;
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
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminAlumniService adminAlumniService;
    private final AlumniProfileService profileService;
    private final OrganisationService organisationService;

    // ── Alumni search ─────────────────────────────────────────────────────────

    @Operation(summary = "Search alumni by name/email/roll and optional graduation year")
    @GetMapping("/alumni")
    public ResponseEntity<List<AlumniSummaryResponse>> searchAlumni(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(adminAlumniService.search(q, year));
    }

    @Operation(summary = "Get the full profile of an alumni by their database ID")
    @GetMapping("/alumni/{id}")
    public ResponseEntity<AlumniProfileResponse> getAlumniProfile(
            @PathVariable @Positive Long id) {
        return ResponseEntity.ok(profileService.getProfileById(id));
    }

    // ── Organisation management ───────────────────────────────────────────────

    @Operation(summary = "Create a new organisation in the master list")
    @PostMapping("/organisations")
    public ResponseEntity<OrganisationResponse> createOrganisation(
            @Valid @RequestBody OrganisationRequest req) {
        OrganisationResponse body = organisationService.create(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(body.getId()).toUri();
        return ResponseEntity.created(location).body(body);
    }

    @Operation(summary = "Update an organisation's name or address")
    @PutMapping("/organisations/{id}")
    public ResponseEntity<OrganisationResponse> updateOrganisation(
            @PathVariable @Positive Long id,
            @Valid @RequestBody OrganisationRequest req) {
        return ResponseEntity.ok(organisationService.update(id, req));
    }

    @Operation(summary = "Delete an organisation (fails if alumni have it in their work history)")
    @DeleteMapping("/organisations/{id}")
    public ResponseEntity<Void> deleteOrganisation(@PathVariable @Positive Long id) {
        organisationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
