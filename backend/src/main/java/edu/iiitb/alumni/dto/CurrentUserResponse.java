package edu.iiitb.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserResponse {
    private String email;
    private String name;
    private String picture;
    private String role;   // "ADMIN" | "ALUMNI" | null
}
