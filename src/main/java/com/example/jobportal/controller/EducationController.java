package com.example.jobportal.controller;

import com.example.jobportal.model.Education;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.security.JwtUtil;
import com.example.jobportal.service.EducationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education")
@RequiredArgsConstructor
public class EducationController {

    private final EducationService educationService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    // ✅ ADD education
    @PostMapping
    public ResponseEntity<Education> addEducation(
            @RequestBody Education education,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        education.setUser(user);

        return ResponseEntity.ok(educationService.saveEducation(education));
    }

    // ✅ GET all education for logged-in user
    @GetMapping
    public ResponseEntity<List<Education>> getEducation(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(educationService.getEducationByUser(user));
    }

    // ✅ DELETE education (with ownership check)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEducation(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Education existingEducation = educationService.getEducationById(id)
                .orElseThrow(() -> new RuntimeException("Education not found with id: " + id));

        if (!existingEducation.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to delete this education");
        }

        educationService.deleteEducation(id);
        return ResponseEntity.ok("Education deleted");
    }

    // ✅ UPDATE education
    @PutMapping("/{id}")
    public ResponseEntity<Education> updateEducation(
            @PathVariable Long id,
            @RequestBody Education education,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // First, get the existing education
        Education existingEducation = educationService.getEducationById(id)
                .orElseThrow(() -> new RuntimeException("Education not found"));

        // Check if the education belongs to the user
        if (!existingEducation.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to update this education");
        }

        // Update fields (using renamed field names matching frontend)
        existingEducation.setDegree(education.getDegree());
        existingEducation.setInstitution(education.getInstitution());
        existingEducation.setStartDate(education.getStartDate());
        existingEducation.setEndDate(education.getEndDate());
        existingEducation.setDescription(education.getDescription());

        return ResponseEntity.ok(educationService.saveEducation(existingEducation));
    }
}
