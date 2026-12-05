package edu.iiitb.alumni.controller;

import edu.iiitb.alumni.dto.OrganisationResponse;
import edu.iiitb.alumni.service.OrganisationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Public endpoint: returns the full organisation master list for alumni dropdowns. */
@RestController
@RequestMapping("/api/organisations")
@RequiredArgsConstructor
@Validated
public class OrganisationController {

    private final OrganisationService organisationService;

    @Operation(summary = "List all organisations (used to populate dropdowns)")
    @GetMapping
    public ResponseEntity<List<OrganisationResponse>> listOrganisations() {
        return ResponseEntity.ok(organisationService.listAll());
    }
}
