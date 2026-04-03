package com.example.jobportal.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobDTO {

    private Long id;
    private String title;
    private String description;
    private String location;
    private String jobType;
    private Double salary;
    private String experienceLevel;
    private String companyName;
}