package edu.iiitb.alumni.security;

import edu.iiitb.alumni.entity.Alumni;
import edu.iiitb.alumni.repository.AdminUserRepository;
import edu.iiitb.alumni.repository.AlumniRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies RoleConverter ADMIN / ALUMNI / no-role mapping against the seeded database.
 * Run with: DB_PASSWORD=<your-password> ./mvnw test
 */
@SpringBootTest
@Transactional
class RoleConverterTest {

    @Autowired RoleConverter roleConverter;
    @Autowired AlumniRepository alumniRepository;
    @Autowired AdminUserRepository adminUserRepository;

    private String alumniEmail;
    private String adminEmail;

    @BeforeEach
    void loadEmails() {
        alumniEmail = alumniRepository.findAll()
                .stream()
                .min(Comparator.comparing(Alumni::getId))
                .orElseThrow()
                .getEmail();

        adminEmail = adminUserRepository.findAll().get(0).getEmail();
    }

    @Test
    void alumniEmail_hasAlumniRole() {
        AbstractAuthenticationToken token = roleConverter.convert(buildJwt(alumniEmail));
        assertThat(token.getAuthorities())
                .anyMatch(a -> "ROLE_ALUMNI".equals(a.getAuthority()));
        assertThat(token.getName()).isEqualTo(alumniEmail);
    }

    @Test
    void adminEmail_hasAdminRole() {
        AbstractAuthenticationToken token = roleConverter.convert(buildJwt(adminEmail));
        assertThat(token.getAuthorities())
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    @Test
    void unknownEmail_hasNoRoles() {
        AbstractAuthenticationToken token = roleConverter.convert(buildJwt("nobody@example.com"));
        assertThat(token.getAuthorities()).isEmpty();
    }

    private static Jwt buildJwt(String email) {
        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .claim("email", email)
                .claim("email_verified", true)
                .build();
    }
}
