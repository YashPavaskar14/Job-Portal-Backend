package com.example.jobportal.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UpdateCompanyRequest {
    private String description;
    private String location;
    private String employeeCount;
    private String industry;
    private String logoUrl;
    private String websiteUrl;
    private List<String> benefits;
}