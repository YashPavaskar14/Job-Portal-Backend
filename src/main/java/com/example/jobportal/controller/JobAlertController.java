package com.example.jobportal.controller;

import com.example.jobportal.model.JobAlert;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.JobAlertRepository;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.security.JwtUtil;
import com.example.jobportal.util.EmailUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8081")
public class JobAlertController {

    private final JobAlertRepository jobAlertRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final EmailUtil emailUtil;

    /**
     * GET /api/alerts/me — Get current user's alert preferences
     */
    @GetMapping("/me")
    public ResponseEntity<?> getAlertPreferences(
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            User user = getUserFromToken(authHeader);
            JobAlert alert = jobAlertRepository.findByUser(user)
                    .orElseGet(() -> createDefaultAlerts(user));
            return ResponseEntity.ok(alert);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get alert preferences",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * PUT /api/alerts/me — Update alert preferences
     */
    @PutMapping("/me")
    public ResponseEntity<?> updateAlertPreferences(
            @RequestBody Map<String, Boolean> preferences,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            User user = getUserFromToken(authHeader);
            JobAlert alert = jobAlertRepository.findByUser(user)
                    .orElseGet(() -> createDefaultAlerts(user));

            if (preferences.containsKey("newJobMatches"))
                alert.setNewJobMatches(preferences.get("newJobMatches"));
            if (preferences.containsKey("applicationUpdates"))
                alert.setApplicationUpdates(preferences.get("applicationUpdates"));
            if (preferences.containsKey("interviewReminders"))
                alert.setInterviewReminders(preferences.get("interviewReminders"));
            if (preferences.containsKey("offerNotifications"))
                alert.setOfferNotifications(preferences.get("offerNotifications"));
            if (preferences.containsKey("emailEnabled"))
                alert.setEmailEnabled(preferences.get("emailEnabled"));

            jobAlertRepository.save(alert);

            return ResponseEntity.ok(Map.of(
                    "message", "Alert preferences updated successfully",
                    "alerts", alert
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to update alert preferences",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * POST /api/alerts/test — Send a test email
     */
    @PostMapping("/test")
    public ResponseEntity<?> sendTestEmail(
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            User user = getUserFromToken(authHeader);
            emailUtil.sendTestEmail(user.getEmail(), user.getFirstName());
            return ResponseEntity.ok(Map.of(
                    "message", "Test email sent to " + user.getEmail()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to send test email",
                    "message", e.getMessage()
            ));
        }
    }

    // ── Helpers ──────────────────────────────────────

    private User getUserFromToken(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private JobAlert createDefaultAlerts(User user) {
        JobAlert alert = new JobAlert();
        alert.setUser(user);
        alert.setNewJobMatches(true);
        alert.setApplicationUpdates(true);
        alert.setInterviewReminders(true);
        alert.setOfferNotifications(true);
        alert.setEmailEnabled(true);
        return jobAlertRepository.save(alert);
    }
}
