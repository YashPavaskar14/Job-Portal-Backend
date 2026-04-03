//package com.example.jobportal.model;
//
//import jakarta.persistence.*;
//import lombok.*;
//
//@Entity
//@Table(name = "certifications")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//public class Certification {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String name;
//    private String issuer;
//    private String year;
//
//    @ManyToOne
//    @JoinColumn(name = "user_id")
//    private User user;
//}

package com.example.jobportal.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "certifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String issuer;
    private String issueDate;    // Add this field
    private String expiryDate;   // Add this field
    private String credentialId; // Add this field
    private String credentialUrl; // Add this field
    private String year;         // Keep existing field

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;
}
