// src/main/java/com/example/jobportal/dto/CompanyDto.java
package com.example.jobportal.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompanyDto {
    private Long id;
    private String name;
    private String logoUrl;
    private String websiteUrl;
    private String industry;
    private String location;
    private String employeeCount;
    private String description;
    private Double rating;
    private Integer reviewCount;
    private Boolean featured;
    private List<String> benefits;
    private Integer openJobCount; // populated from jobs table
}