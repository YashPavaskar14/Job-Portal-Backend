package com.example.jobportal.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    private String firstName;
    private String lastName;
//    private String name;
    private String email;
    private String password;

    private String role; // Make sure this field exists
    private String companyName; // For employer registration
}