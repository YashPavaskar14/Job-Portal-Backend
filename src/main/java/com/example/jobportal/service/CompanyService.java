//package com.example.jobportal.service;
//
//import com.example.jobportal.model.Company;
//import com.example.jobportal.repository.CompanyRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.util.Optional;
//
////@Service
////@RequiredArgsConstructor
////public class CompanyService {
////
////    private final CompanyRepository companyRepository;
////
////    public Optional<Company> findByName(String name) {
////        return companyRepository.findAll()
////                .stream()
////                .filter(c -> c.getName().equalsIgnoreCase(name))
////                .findFirst();
////    }
////
////    public Company save(Company company) {
////        return companyRepository.save(company);
////    }
////}
//@Service
//@RequiredArgsConstructor
//public class CompanyService {
//
//    private final CompanyRepository companyRepository;
//
//    public Optional<Company> findByName(String name) {
//        return companyRepository.findByNameIgnoreCase(name);
//    }
//
//    public Company save(Company company) {
//        return companyRepository.save(company);
//    }
//}

// src/main/java/com/example/jobportal/service/CompanyService.java
package com.example.jobportal.service;

import com.example.jobportal.dto.CompanyDto;
import com.example.jobportal.model.Company;
import com.example.jobportal.repository.CompanyRepository;
import com.example.jobportal.repository.JobRepository; // your existing job repo
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import com.example.jobportal.dto.UpdateCompanyRequest;
import com.example.jobportal.exception.ResourceNotFoundException;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository; // inject to count open jobs

    public List<CompanyDto> getAllCompanies(String search, String industry) {
        List<Company> companies;

        boolean hasSearch = search != null && !search.isBlank();
        boolean hasIndustry = industry != null && !industry.isBlank() && !industry.equals("All Industries");

        if (hasSearch || hasIndustry) {
            companies = companyRepository.findByFilters(
                    hasSearch ? search : null,
                    hasIndustry ? industry : null
            );
        } else {
            companies = companyRepository.findAll();
        }

        return companies.stream().map(this::toDto).collect(Collectors.toList());
    }

    public CompanyDto getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
        return toDto(company);
    }

    private CompanyDto toDto(Company c) {
        // Count open jobs for this company — adjust query to match your Job entity
//        int openJobs = jobRepository.countByCompanyIdAndStatus(c.getId(), "OPEN"); // adapt as needed

        // REPLACE WITH THIS:
        int openJobs = jobRepository.countByCompanyId(c.getId());

        return CompanyDto.builder()
                .id(c.getId())
                .name(c.getName())
                .logoUrl(c.getLogoUrl())
                .websiteUrl(c.getWebsiteUrl())
                .industry(c.getIndustry())
                .location(c.getLocation())
                .employeeCount(c.getEmployeeCount())
                .description(c.getDescription())
                .rating(c.getRating())
                .reviewCount(c.getReviewCount())
                .featured(c.getFeatured())
                .benefits(c.getBenefits())
                .openJobCount(openJobs)
                .build();
    }

    public CompanyDto updateCompany(Long id, UpdateCompanyRequest req) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));

        if (req.getDescription() != null) company.setDescription(req.getDescription());
        if (req.getLocation() != null) company.setLocation(req.getLocation());
        if (req.getEmployeeCount() != null) company.setEmployeeCount(req.getEmployeeCount());
        if (req.getIndustry() != null) company.setIndustry(req.getIndustry());
        company.setLogoUrl(req.getLogoUrl());
        company.setWebsiteUrl(req.getWebsiteUrl()); // always update (null clears the website)
        if (req.getBenefits() != null) company.setBenefits(req.getBenefits());

        companyRepository.save(company);
        return toDto(company);
    }
}