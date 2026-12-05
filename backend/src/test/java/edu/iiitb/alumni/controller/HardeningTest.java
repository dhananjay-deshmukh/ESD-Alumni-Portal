package edu.iiitb.alumni.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.iiitb.alumni.entity.Alumni;
import edu.iiitb.alumni.entity.Organisation;
import edu.iiitb.alumni.repository.AdminUserRepository;
import edu.iiitb.alumni.repository.AlumniRepository;
import edu.iiitb.alumni.repository.OrganisationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Edge-case hardening tests: every scenario must return a non-500 ApiError JSON response.
 * Run with: DB_PASSWORD=<your-password> ./mvnw test
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HardeningTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired AlumniRepository alumniRepository;
    @Autowired AdminUserRepository adminUserRepository;
    @Autowired OrganisationRepository organisationRepository;

    private String alumniEmail;
    private String adminEmail;

    @BeforeEach
    void loadEmails() {
        List<Alumni> sorted = alumniRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Alumni::getId))
                .toList();
        alumniEmail = sorted.get(0).getEmail();
        adminEmail  = adminUserRepository.findAll().get(0).getEmail();
    }

    // ── Custom matcher: status must not be 500 ────────────────────────────────

    private static ResultMatcher not500() {
        return result -> assertNotEquals(500, result.getResponse().getStatus(),
                "Expected non-500 but got 500. Response: " + result.getResponse().getContentAsString());
    }

    // ── Token helpers ─────────────────────────────────────────────────────────

    private org.springframework.test.web.servlet.request.RequestPostProcessor alumniToken() {
        return jwt().jwt(j -> j.subject(alumniEmail))
                .authorities(new SimpleGrantedAuthority("ROLE_ALUMNI"));
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor adminToken() {
        return jwt().jwt(j -> j.subject(adminEmail))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    // ── 1. Empty body on POST /educations ─────────────────────────────────────

    @Test
    void post_emptyBody_returns400ApiError() throws Exception {
        mockMvc.perform(post("/api/alumni/me/educations")
                .with(alumniToken())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(not500())
                .andExpect(jsonPath("$.status").exists());
    }

    // ── 2. Body "null" on POST /educations ───────────────────────────────────

    @Test
    void post_nullBody_returns400ApiError() throws Exception {
        mockMvc.perform(post("/api/alumni/me/educations")
                .with(alumniToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("null"))
                .andExpect(not500())
                .andExpect(jsonPath("$.status").exists());
    }

    // ── 3. Wrong Content-Type (text/plain) → 415 ─────────────────────────────

    @Test
    void post_wrongContentType_returns415() throws Exception {
        mockMvc.perform(post("/api/alumni/me/educations")
                .with(alumniToken())
                .contentType(MediaType.TEXT_PLAIN)
                .content("some text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }

    // ── 4a. 300-char degree in education → 400 ───────────────────────────────

    @Test
    void post_oversizedDegree_returns400() throws Exception {
        String big = "x".repeat(300);
        Map<String, Object> body = Map.of(
                "degree", big,
                "collegeName", "IIIT Bangalore",
                "joiningYear", 2015,
                "passingYear", 2019
        );
        mockMvc.perform(post("/api/alumni/me/educations")
                .with(alumniToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // ── 4b. 300-char org name in admin create → 400 ───────────────────────────

    @Test
    void post_oversizedOrgName_returns400() throws Exception {
        String big = "x".repeat(300);
        Map<String, Object> body = Map.of("name", big);
        mockMvc.perform(post("/api/admin/organisations")
                .with(adminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // ── 5. year=abc on admin alumni search → 400 ─────────────────────────────

    @Test
    void adminSearch_nonNumericYear_returns400() throws Exception {
        mockMvc.perform(get("/api/admin/alumni")
                .with(adminToken())
                .param("year", "abc"))
                .andExpect(not500())
                .andExpect(jsonPath("$.status").exists());
    }

    // ── 6. id=0 on path variable → 400 (@Positive constraint) ────────────────

    @Test
    void get_idZero_returns400() throws Exception {
        mockMvc.perform(get("/api/admin/alumni/0")
                .with(adminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // ── 7. id overflows Long → 400 (number format exception) ─────────────────

    @Test
    void get_idOverflow_returns400() throws Exception {
        mockMvc.perform(get("/api/admin/alumni/99999999999999999999")
                .with(adminToken()))
                .andExpect(not500())
                .andExpect(jsonPath("$.status").exists());
    }

    // ── 8. leavingDate with invalid date "2023-13-45" → 400 ──────────────────

    @Test
    void post_invalidDate_returns400() throws Exception {
        // Find any organisation ID to use in the request body
        Long orgId = organisationRepository.findAllByOrderByNameAsc().get(0).getId();
        String body = """
                {
                  "organisationId": %d,
                  "position": "Engineer",
                  "joiningDate": "2020-01-01",
                  "leavingDate": "2023-13-45"
                }
                """.formatted(orgId);
        mockMvc.perform(post("/api/alumni/me/organisations")
                .with(alumniToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(not500())
                .andExpect(jsonPath("$.status").exists());
    }

    // ── 9. organisationId deleted after loading → 404 ────────────────────────

    @Test
    void post_deletedOrgId_returns404() throws Exception {
        // Create a temporary org and immediately delete it; Hibernate flushes within the tx
        Organisation temp = new Organisation();
        temp.setName("TempOrgForHardeningTest");
        organisationRepository.save(temp);
        organisationRepository.flush();
        Long deletedId = temp.getId();
        organisationRepository.delete(temp);
        organisationRepository.flush();

        String body = """
                {
                  "organisationId": %d,
                  "position": "Engineer",
                  "joiningDate": "2022-06-01"
                }
                """.formatted(deletedId);
        mockMvc.perform(post("/api/alumni/me/organisations")
                .with(alumniToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ── 10. Whitespace-only position → 400 (@NotBlank) ───────────────────────

    @Test
    void post_blankPosition_returns400() throws Exception {
        Long orgId = organisationRepository.findAllByOrderByNameAsc().get(0).getId();
        String body = """
                {
                  "organisationId": %d,
                  "position": "   ",
                  "joiningDate": "2020-01-01"
                }
                """.formatted(orgId);
        mockMvc.perform(post("/api/alumni/me/organisations")
                .with(alumniToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
