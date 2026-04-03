// src/main/java/com/example/jobportal/controller/CompanyController.java
package com.example.jobportal.controller;

import com.example.jobportal.dto.CompanyDto;
import com.example.jobportal.model.Company;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.CompanyRepository;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.security.JwtUtil;
import com.example.jobportal.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import com.example.jobportal.dto.UpdateCompanyRequest;
import com.example.jobportal.model.Job;
import com.example.jobportal.repository.JobRepository;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "http://localhost:8081")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    // POST /api/companies — Create a company and link to the current user
    @PostMapping
    public ResponseEntity<?> createCompany(
            @RequestBody Map<String, String> request,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String name = request.get("name");
            if (name == null || name.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Company name is required"));
            }

            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Check if user already has a company
            if (user.getCompany() != null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "message", "You already have a company linked to your account",
                    "id", user.getCompany().getId()
                ));
            }

            Company company = Company.builder().name(name).build();
            Company saved = companyRepository.save(company);

            // Link company to user
            user.setCompany(saved);
            userRepository.save(user);

            return ResponseEntity.ok(Map.of(
                "id", saved.getId(),
                "name", saved.getName(),
                "message", "Company created successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<CompanyDto>> getCompanies(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String industry
    ) {
        return ResponseEntity.ok(companyService.getAllCompanies(search, industry));
    }

//    @GetMapping("/{id}")
//    public ResponseEntity<CompanyDto> getCompanyById(@PathVariable Long id) {
//        return ResponseEntity.ok(companyService.getCompanyById(id));
//    }
        @GetMapping("/{id}")
        public ResponseEntity<CompanyDto> getCompanyById(@PathVariable("id") Long id) {
            return ResponseEntity.ok(companyService.getCompanyById(id));
        }

//    // ← ADD THIS
//    @PutMapping("/{id}")
//    public ResponseEntity<CompanyDto> updateCompany(
//            @PathVariable Long id,
//            @RequestBody UpdateCompanyRequest request
//    ) {
//        return ResponseEntity.ok(companyService.updateCompany(id, request));
//    }

    // REPLACE WITH:
    @PutMapping("/{id}")
    public ResponseEntity<CompanyDto> updateCompany(
            @PathVariable("id") Long id,
            @RequestBody UpdateCompanyRequest request
    ) {
        return ResponseEntity.ok(companyService.updateCompany(id, request));
    }

    @GetMapping("/{id}/jobs")
    public ResponseEntity<List<Job>> getJobsByCompany(@PathVariable("id") Long id) {
        List<Job> jobs = jobRepository.findByCompanyId(id);
        return ResponseEntity.ok(jobs);
    }
}