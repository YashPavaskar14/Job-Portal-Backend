//package com.example.jobportal.model;
//
//import jakarta.persistence.*;
//import lombok.*;
//
//@Entity
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//public class Company {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//
//    @Column(unique = true, nullable = false)
//    private String name;
//
//    @Column(length = 2000)
//    private String description;
//
//    private String location;
//}

// src/main/java/com/example/jobportal/entity/Company.java
package com.example.jobportal.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "company")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String logoUrl;

    @Column(length = 1000)
    private String websiteUrl;

    @Column(length = 500)
    private String industry;

    @Column(length = 500)
    private String location;

    @Column(length = 500)
    private String employeeCount; // e.g. "1000-5000"

    @Column(columnDefinition = "TEXT")
    private String description;

    private Double rating;

    private Integer reviewCount;

    private Boolean featured = false;

    // Stored as comma-separated string, or use @ElementCollection
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "company_benefits", joinColumns = @JoinColumn(name = "company_id"))
    @Column(name = "benefit")
    private List<String> benefits;
}