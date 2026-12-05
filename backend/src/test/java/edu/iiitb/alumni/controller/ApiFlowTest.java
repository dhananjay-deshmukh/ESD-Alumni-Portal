package edu.iiitb.alumni.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.iiitb.alumni.dto.AlumniOrganisationRequest;
import edu.iiitb.alumni.dto.EducationRequest;
import edu.iiitb.alumni.dto.OrganisationRequest;
import edu.iiitb.alumni.dto.UpdateContactRequest;
import edu.iiitb.alumni.entity.Alumni;
import edu.iiitb.alumni.repository.AlumniEducationRepository;
import edu.iiitb.alumni.repository.AlumniOrganisationRepository;
import edu.iiitb.alumni.repository.AlumniRepository;
import edu.iiitb.alumni.repository.OrganisationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests that run against the seeded MySQL database.
 * @Transactional rolls back every write so tests are fully independent.
 * Run with: DB_PASSWORD=<your-password> ./mvnw test
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiFlowTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired AlumniRepository alumniRepository;
    @Autowired AlumniEducationRepository educationRepository;
    @Autowired AlumniOrganisationRepository stintRepository;
    @Autowired OrganisationRepository organisationRepository;

    // Loaded from the DB in @BeforeEach — no hard-coded Gmail addresses
    private String firstEmail;
    private Long firstAlumniId;
    private Long secondAlumniId;
    private Long secondAlumniEduId;
    private Long usedOrgId;
    private Long unusedOrgId;   // "Juspay" — no alumni stints in seed data

    @BeforeEach
    void loadSeedIds() {
        List<Alumni> byId = alumniRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Alumni::getId))
                .toList();

        firstAlumniId  = byId.get(0).getId();
        firstEmail     = byId.get(0).getEmail();
        secondAlumniId = byId.get(1).getId();

        // Education record owned by the SECOND alumnus — used for ownership checks
        secondAlumniEduId = educationRepository
                .findByAlumni_IdOrderByPassingYearDesc(secondAlumniId)
                .get(0).getId();

        // Any organisation that has at least one alumni stint
        usedOrgId = stintRepository.findAllForAlumni(firstAlumniId)
                .get(0).getOrganisation().getId();

        // "Juspay" has no stints in the seed data
        unusedOrgId = organisationRepository.findAllByOrderByNameAsc()
                .stream()
                .filter(o -> "Juspay".equals(o.getName()))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    // =========================================================================
    // Normal flows
    // =========================================================================

    @Test
    void getProfile_200_withNameEducationsOrganisations() throws Exception {
        mockMvc.perform(get("/api/alumni/me")
                        .header("X-User-Email", firstEmail))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").isNotEmpty())
                .andExpect(jsonPath("$.educations").isArray())
                .andExpect(jsonPath("$.organisations").isArray());
    }

    @Test
    void updateContact_valid_200() throws Exception {
        var req = new UpdateContactRequest("9876543210", null, null);
        mockMvc.perform(put("/api/alumni/me/contact")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contactNumber").value("9876543210"));
    }

    @Test
    void addEducation_201() throws Exception {
        var req = new EducationRequest("B.Sc. Mathematics", "Delhi University", null, 2010, 2013);
        mockMvc.perform(post("/api/alumni/me/educations")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/alumni/me/educations/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.degree").value("B.Sc. Mathematics"));
    }

    @Test
    void updateEducation_200() throws Exception {
        // Use the first alumnus's own education record
        Long ownEduId = educationRepository
                .findByAlumni_IdOrderByPassingYearDesc(firstAlumniId)
                .get(0).getId();

        var req = new EducationRequest("M.Tech. Updated", "IIIT Bangalore", null, 2019, 2023);
        mockMvc.perform(put("/api/alumni/me/educations/" + ownEduId)
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.degree").value("M.Tech. Updated"));
    }

    @Test
    void deleteEducation_204() throws Exception {
        // Add a new record, then delete it — avoids disturbing seed data
        var addReq = new EducationRequest("Diploma", "Some College", null, 2008, 2010);
        var addResult = mockMvc.perform(post("/api/alumni/me/educations")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addReq)))
                .andExpect(status().isCreated())
                .andReturn();

        String location = addResult.getResponse().getHeader("Location");
        String newId = location.substring(location.lastIndexOf('/') + 1);

        mockMvc.perform(delete("/api/alumni/me/educations/" + newId)
                        .header("X-User-Email", firstEmail))
                .andExpect(status().isNoContent());
    }

    @Test
    void addOrganisationStint_201() throws Exception {
        var req = new AlumniOrganisationRequest(unusedOrgId, "Software Engineer",
                LocalDate.of(2024, 1, 15), null);
        mockMvc.perform(post("/api/alumni/me/organisations")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.current").value(true));
    }

    @Test
    void listOrganisations_200_10Items() throws Exception {
        mockMvc.perform(get("/api/organisations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));
    }

    @Test
    void adminSearch_q_mehta_findsArjun() throws Exception {
        mockMvc.perform(get("/api/admin/alumni").param("q", "mehta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fullName", containsString("Mehta")));
    }

    @Test
    void adminCreateOrganisation_201() throws Exception {
        var req = new OrganisationRequest("New Test Company", "Bengaluru");
        mockMvc.perform(post("/api/admin/organisations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Test Company"));
    }

    // =========================================================================
    // Exception flows — status AND message / fieldErrors
    // =========================================================================

    @Test
    void noHeader_401() throws Exception {
        mockMvc.perform(get("/api/alumni/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Login required"));
    }

    @Test
    void unknownEmail_404() throws Exception {
        mockMvc.perform(get("/api/alumni/me")
                        .header("X-User-Email", "nobody@example.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("not found")));
    }

    @Test
    void invalidContactNumber_400_withFieldError() throws Exception {
        var req = new UpdateContactRequest("12345", null, null);
        mockMvc.perform(put("/api/alumni/me/contact")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.contactNumber").exists());
    }

    @Test
    void secondaryEmailEqualsLoginEmail_400() throws Exception {
        // secondaryEmail set to the caller's own login email
        var req = new UpdateContactRequest("9876543210", firstEmail, null);
        mockMvc.perform(put("/api/alumni/me/contact")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("login email")));
    }

    @Test
    void educationYearOrder_400_withFieldError() throws Exception {
        var req = new EducationRequest("B.Tech.", "IIIT", null, 2022, 2019);
        mockMvc.perform(post("/api/alumni/me/educations")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.yearOrderValid").exists());
    }

    @Test
    void ownershipCheck_otherAlumnusEducation_404() throws Exception {
        // PUT on a record that belongs to the second alumnus, using the first alumnus's email
        var req = new EducationRequest("M.Tech.", "IIIT", null, 2019, 2023);
        mockMvc.perform(put("/api/alumni/me/educations/" + secondAlumniEduId)
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownOrganisationId_404() throws Exception {
        var req = new AlumniOrganisationRequest(9999L, "Engineer",
                LocalDate.of(2024, 1, 1), null);
        mockMvc.perform(post("/api/alumni/me/organisations")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("not found")));
    }

    @Test
    void duplicateStint_409() throws Exception {
        // Add a Juspay stint, then try to add the same one again
        var req = new AlumniOrganisationRequest(unusedOrgId, "Engineer",
                LocalDate.of(2024, 3, 1), null);
        String body = objectMapper.writeValueAsString(req);

        mockMvc.perform(post("/api/alumni/me/organisations")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/alumni/me/organisations")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already added")));
    }

    @Test
    void adminCreateOrganisation_duplicateName_caseInsensitive_409() throws Exception {
        // "infosys bengaluru" is a different-cased variant of the seed row
        var req = new OrganisationRequest("infosys bengaluru", null);
        mockMvc.perform(post("/api/admin/organisations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already exists")));
    }

    @Test
    void adminDeleteOrganisation_usedByAlumni_409() throws Exception {
        mockMvc.perform(delete("/api/admin/organisations/" + usedOrgId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("work history")));
    }

    @Test
    void adminDeleteOrganisation_unused_204() throws Exception {
        mockMvc.perform(delete("/api/admin/organisations/" + unusedOrgId))
                .andExpect(status().isNoContent());
    }

    @Test
    void malformedJsonBody_400() throws Exception {
        mockMvc.perform(put("/api/alumni/me/contact")
                        .header("X-User-Email", firstEmail)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad json}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed request"));
    }

    @Test
    void pathIdNonNumeric_400() throws Exception {
        mockMvc.perform(delete("/api/alumni/me/educations/abc")
                        .header("X-User-Email", firstEmail))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed request"));
    }

    @Test
    void pathIdNegative_400() throws Exception {
        mockMvc.perform(delete("/api/alumni/me/educations/-5")
                        .header("X-User-Email", firstEmail))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongHttpMethod_405() throws Exception {
        mockMvc.perform(patch("/api/alumni/me/contact")
                        .header("X-User-Email", firstEmail))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }
}
