package com.example.jobportal.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Long userId;
    private String email;
    private String firstName;
    private String role;

    // In your AuthResponse DTO (whatever it's called)
    private Long companyId; // ADD THIS
}