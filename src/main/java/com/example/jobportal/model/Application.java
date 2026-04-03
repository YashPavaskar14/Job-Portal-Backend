package com.example.jobportal.model;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnoreProperties({"password", "about", "skills", "company", "hibernateLazyInitializer", "handler", "backgroundImageUrl", "linkedin", "github", "website"})
    private User user;

    @ManyToOne
    @JsonIgnoreProperties({"employer", "hibernateLazyInitializer", "handler"})
    private Job job;

    private String resumeUrl;
    private String coverLetter;
    private String status;

    // Offer-related fields
    @Column(length = 2000)
    private String offerMessage;
    private Double offerSalary;
    private String userResponse; // ACCEPTED, DECLINED, or null

    private LocalDateTime appliedDate;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        appliedDate = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}