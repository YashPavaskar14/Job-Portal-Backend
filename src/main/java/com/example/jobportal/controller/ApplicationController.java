package com.example.jobportal.controller;

import com.example.jobportal.model.Application;
import com.example.jobportal.model.Job;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.ApplicationRepository;
import com.example.jobportal.repository.JobRepository;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.security.JwtUtil;
import com.example.jobportal.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8081")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final JwtUtil jwtUtil;

    /**
     * POST /api/applications/apply — Submit a job application
     */
    @PostMapping("/apply")
    public ResponseEntity<?> applyToJob(
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Long jobId = Long.valueOf(request.get("jobId").toString());
            String coverLetter = request.get("coverLetter") != null
                    ? request.get("coverLetter").toString()
                    : "";

            // Use user's profile resume URL
            String resumeUrl = user.getResumeUrl() != null ? user.getResumeUrl() : "";

            Application application = applicationService.applyJob(
                    user.getId(), jobId, resumeUrl, coverLetter
            );

            return ResponseEntity.ok(Map.of(
                    "message", "Application submitted successfully!",
                    "applicationId", application.getId(),
                    "status", application.getStatus()
            ));

        } catch (RuntimeException e) {
            if (e.getMessage().contains("Already applied")) {
                return ResponseEntity.status(409).body(Map.of(
                        "error", "Already applied",
                        "message", "You have already applied for this job"
                ));
            }
            return ResponseEntity.status(400).body(Map.of(
                    "error", "Application failed",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Server error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * GET /api/applications/my — Get current user's applications
     */
    @GetMapping("/my")
    public ResponseEntity<?> getMyApplications(
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<Application> applications = applicationService.getApplicationsByUser(user.getId());

            return ResponseEntity.ok(applications);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get applications",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * GET /api/applications/check/{jobId} — Check if user already applied
     */
    @GetMapping("/check/{jobId}")
    public ResponseEntity<?> checkIfApplied(
            @PathVariable("jobId") Long jobId,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Job job = jobRepository.findById(jobId)
                    .orElseThrow(() -> new RuntimeException("Job not found"));

            boolean hasApplied = applicationRepository.existsByUserAndJob(user, job);

            return ResponseEntity.ok(Map.of(
                    "applied", hasApplied
            ));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Check failed",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * GET /api/applications/{id} — Get a single application by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getApplicationById(
            @PathVariable("id") Long id,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Application application = applicationService.getApplicationById(id);

            // Verify this application belongs to the user
            if (!application.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body(Map.of(
                        "error", "Unauthorized",
                        "message", "This application does not belong to you"
                ));
            }

            return ResponseEntity.ok(application);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get application",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * PUT /api/applications/{id}/respond — User accepts or declines an offer
     */
    @PutMapping("/{id}/respond")
    public ResponseEntity<?> respondToOffer(
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> request,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String response = request.get("response");
            if (response == null || response.isBlank()) {
                return ResponseEntity.status(400).body(Map.of(
                        "error", "Invalid request",
                        "message", "Response is required (ACCEPTED or DECLINED)"
                ));
            }

            Application application = applicationService.respondToOffer(id, user.getId(), response);

            return ResponseEntity.ok(Map.of(
                    "message", "Offer " + response.toLowerCase() + " successfully",
                    "status", application.getStatus(),
                    "userResponse", application.getUserResponse()
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of(
                    "error", "Failed to respond to offer",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Server error",
                    "message", e.getMessage()
            ));
        }
    }
}
