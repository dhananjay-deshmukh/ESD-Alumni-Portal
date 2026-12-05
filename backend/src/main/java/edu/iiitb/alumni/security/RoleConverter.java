package edu.iiitb.alumni.security;

import edu.iiitb.alumni.repository.AdminUserRepository;
import edu.iiitb.alumni.repository.AlumniRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Derives ROLE_ADMIN and/or ROLE_ALUMNI from the JWT's email claim by querying the
 * local database. Runs on every authenticated request — intentionally lightweight.
 */
@Component
@RequiredArgsConstructor
public class RoleConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final AdminUserRepository adminUserRepository;
    private final AlumniRepository alumniRepository;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null) {
            return new JwtAuthenticationToken(jwt, List.of());
        }
        email = email.toLowerCase();

        List<GrantedAuthority> authorities = new ArrayList<>();
        if (adminUserRepository.existsByEmailIgnoreCase(email))
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if (alumniRepository.existsByEmailIgnoreCase(email))
            authorities.add(new SimpleGrantedAuthority("ROLE_ALUMNI"));

        // Set the principal name to the lower-cased email so CurrentUser.email() is consistent
        return new JwtAuthenticationToken(jwt, authorities, email);
    }
}
