//package com.example.jobportal.model;
//
//
//import jakarta.persistence.*;
//import lombok.*;
//
//@Entity
//@Getter
//@Setter
//public class Job {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String title;
//    private String description;
//    private String location;
//    private String jobType;
//    private Double salary;
//    private String experienceLevel;
//    private boolean isPublic;
//
//    @ManyToOne
//    private Company company;
//
//    @ManyToOne
//    @JoinColumn(name = "employer_id")
//    private User employer;  // Make sure this exists and is populated
//}

package com.example.jobportal.model;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Job {

//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String title;
//
//    @Column(length = 2000)
//    private String description;
//
//    private String location;
//    private String jobType;
//    private Double salary;
//    private String experienceLevel;
//
//    @Column(name = "is_public")
//    private boolean isPublic = true;
//
//    @ManyToOne
//    @JoinColumn(name = "company_id")
//    private Company company;
//
//
//    @ManyToOne
//    @JoinColumn(name = "employer_id")
//    private User employer;
//
//
//
//    @Column(length = 2000)   // ✅ ADD THIS
//    private String requirements;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 2000)
    private String requirements;   // ✅ ADD THIS

    private String location;
    private String jobType;
    private Double salary;
    private String experienceLevel;

    @Column(name = "is_public")
    private boolean isPublic = true;

    @ManyToOne
    @JoinColumn(name = "company_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Company company;

    @ManyToOne
    @JoinColumn(name = "employer_id")
    @JsonIgnoreProperties({"password", "about", "skills", "company", "hibernateLazyInitializer", "handler", "resumeUrl", "resumeFileName", "backgroundImageUrl", "profileImageUrl", "linkedin", "github", "website"})
    private User employer;

}