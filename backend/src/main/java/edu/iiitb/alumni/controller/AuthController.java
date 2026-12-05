package edu.iiitb.alumni.controller;

import edu.iiitb.alumni.dto.CurrentUserResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Operation(summary = "Return the current user's email, display name, picture URL, and role")
    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> me(Authentication authentication) {
        JwtAuthenticationToken jwtAuth = (JwtAuthenticationToken) authentication;
        Jwt jwt = jwtAuth.getToken();

        String email = jwtAuth.getName();
        String name = jwt.getClaimAsString("name");
        String picture = jwt.getClaimAsString("picture");

        // Prefer ADMIN; fall through to ALUMNI; null if neither
        String role = null;
        for (GrantedAuthority authority : jwtAuth.getAuthorities()) {
            String a = authority.getAuthority();
            if ("ROLE_ADMIN".equals(a)) { role = "ADMIN"; break; }
            if ("ROLE_ALUMNI".equals(a)) role = "ALUMNI";
        }

        return ResponseEntity.ok(new CurrentUserResponse(email, name, picture, role));
    }
}
