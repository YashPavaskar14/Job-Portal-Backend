package com.example.jobportal.controller;

import com.example.jobportal.model.Experience;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.security.JwtUtil;
import com.example.jobportal.service.ExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/experience")
@RequiredArgsConstructor
public class ExperienceController {

    private final ExperienceService experienceService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    // ✅ ADD experience
    @PostMapping
    public ResponseEntity<Experience> addExperience(
            @RequestBody Experience experience,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        experience.setUser(user);

        return ResponseEntity.ok(experienceService.saveExperience(experience));
    }

    // ✅ GET all experience for logged-in user
    @GetMapping
    public ResponseEntity<List<Experience>> getExperience(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(experienceService.getExperienceByUser(user));
    }

    // ✅ DELETE experience (with ownership check)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExperience(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Experience existingExperience = experienceService.getExperienceById(id)
                .orElseThrow(() -> new RuntimeException("Experience not found with id: " + id));

        // Check if the experience belongs to the user
        if (!existingExperience.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to delete this experience");
        }

        experienceService.deleteExperience(id);
        return ResponseEntity.ok("Experience deleted");
    }

//    @PutMapping("/{id}")
//    public ResponseEntity<Experience> updateExperience(
//            @PathVariable Long id,
//            @RequestBody Experience updatedExperience
//    ) {
//        Experience exp = experienceService.getById(id);
//
//        exp.setTitle(updatedExperience.getTitle());
//        exp.setCompany(updatedExperience.getCompany());
//        exp.setStartDate(updatedExperience.getStartDate());
//        exp.setEndDate(updatedExperience.getEndDate());
//        exp.setDescription(updatedExperience.getDescription());
//
//        return ResponseEntity.ok(experienceService.saveExperience(exp));
//    }

    // ✅ UPDATE experience
    @PutMapping("/{id}")
    public ResponseEntity<Experience> updateExperience(
            @PathVariable Long id,
            @RequestBody Experience experience,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // First, get the existing experience
        Experience existingExperience = experienceService.getExperienceById(id)
                .orElseThrow(() -> new RuntimeException("Experience not found"));

        // Check if the experience belongs to the user
        if (!existingExperience.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to update this experience");
        }

        // Update fields
        existingExperience.setTitle(experience.getTitle());
        existingExperience.setCompany(experience.getCompany());
        existingExperience.setLocation(experience.getLocation());
        existingExperience.setStartDate(experience.getStartDate());
        existingExperience.setEndDate(experience.getEndDate());
        existingExperience.setCurrentlyWorking(experience.getCurrentlyWorking());
        existingExperience.setDescription(experience.getDescription());

        return ResponseEntity.ok(experienceService.saveExperience(existingExperience));
    }

}
