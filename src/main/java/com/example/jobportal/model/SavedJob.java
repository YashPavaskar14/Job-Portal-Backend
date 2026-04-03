package com.example.jobportal.model;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
public class SavedJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Job job;
}
