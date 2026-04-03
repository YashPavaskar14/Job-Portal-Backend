//package com.example.jobportal.model;
//
//
//import jakarta.persistence.*;
//import lombok.*;
//import net.minidev.json.annotate.JsonIgnore;
//
//@Entity
//@Table(name = "users")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//public class User {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//
//    @Column(nullable = false)
//    private String firstName;
//
//    @Column(nullable = false)
//    private String lastName;
//
//
////    private String name;
//    private String email;
//
//    @JsonIgnore
//    private String password;
//
//    @Enumerated(EnumType.STRING)
//    private Role role;
//
//    // PROFILE FIELDS
//    @Column(length = 1000)
//    private String about;
//
//    private String skills;
////    private String certifications;
////    private String experience;
//
//
//    private String headline;
//    private String phone;
//    private String location;
//
//
//    private String linkedin;
//    private String github;
//    private String website;
//
//    // FILES
//    private String profileImageUrl;
//    private String resumeUrl;
////
////    // ✅ Profile photo path
////    private String profilePhoto;
//}


package com.example.jobportal.model;

import jakarta.persistence.*;
import lombok.*;
import net.minidev.json.annotate.JsonIgnore;
import com.example.jobportal.model.Company;


import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String email;

    @JsonIgnore
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    // PROFILE FIELDS
    @Column(length = 1000)
    private String about;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_skills", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "skill")
    private List<String> skills;
    private String headline;
    private String phone;
    private String location;
    private String linkedin;
    private String github;
    private String website;

    // FILES
    private String profileImageUrl;
    private String resumeUrl;
    private String resumeFileName; // Original filename like "yashraj_resume.pdf"
    @Column(name = "background_image_url")
    private String backgroundImageUrl;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_provider")
    private AuthProvider authProvider = AuthProvider.LOCAL;

    @Column(name = "email_verified", columnDefinition = "boolean default false")
    private Boolean emailVerified = false;

    @Column(name = "verification_token")
    private String verificationToken;
}