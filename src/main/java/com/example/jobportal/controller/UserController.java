


package com.example.jobportal.controller;

import com.example.jobportal.model.Application;
import com.example.jobportal.model.SavedJob;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.ApplicationRepository;
import com.example.jobportal.repository.SavedJobRepository;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.security.JwtUtil;
import com.example.jobportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8081") // Add this for frontend
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final SavedJobRepository savedJobRepository;

    // ---------------- EXISTING CODE (UNCHANGED) ----------------

    @GetMapping("/{id}")
    public User getProfile(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PutMapping("/{id}")
    public User updateProfile(
            @PathVariable Long id,
            @RequestBody User user) {
        return userService.updateProfile(id, user);
    }

    @PostMapping("/{userId}/save-job/{jobId}")
    public String saveJob(
            @PathVariable Long userId,
            @PathVariable Long jobId) {
        userService.saveJob(userId, jobId);
        return "Job saved successfully";
    }

    @GetMapping("/{userId}/saved-jobs")
    public List<SavedJob> getSavedJobs(@PathVariable Long userId) {
        return userService.getSavedJobs(userId);
    }

    /**
     * POST /api/users/me/toggle-save/{jobId} — Toggle save/unsave a job (JWT-based)
     */
    @PostMapping("/me/toggle-save/{jobId}")
    public ResponseEntity<?> toggleSaveJob(
            @PathVariable Long jobId,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            boolean saved = userService.toggleSaveJob(user.getId(), jobId);

            return ResponseEntity.ok(Map.of(
                    "saved", saved,
                    "message", saved ? "Job saved" : "Job unsaved"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to toggle save",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * GET /api/users/me/saved-job-ids — Get IDs of saved jobs for current user
     */
    @GetMapping("/me/saved-job-ids")
    public ResponseEntity<?> getSavedJobIds(
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<Long> ids = userService.getSavedJobIds(user.getId());
            return ResponseEntity.ok(ids);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get saved jobs",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * GET /api/users/me/saved-jobs — Get full saved job details for current user
     */
    @GetMapping("/me/saved-jobs")
    public ResponseEntity<?> getMySavedJobs(
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<SavedJob> savedJobs = userService.getSavedJobs(user.getId());
            // Extract the Job objects from SavedJob entities
            List<com.example.jobportal.model.Job> jobs = savedJobs.stream()
                    .map(SavedJob::getJob)
                    .toList();
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get saved jobs",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/{userId}/dashboard")
    public String dashboard(@PathVariable Long userId) {
        return "Dashboard loaded for user ID: " + userId;
    }

    // ---------------- FIXED /me API ----------------

    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(user);
    }

    // ---------------- NEW: UPDATE CURRENT USER PROFILE ----------------

    @PutMapping("/me")
    public ResponseEntity<User> updateCurrentUser(
            @RequestBody User updatedUser,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);

        System.out.println("=== DEBUG: UPDATE PROFILE ===");
        System.out.println("Request received for email: " + email);
        System.out.println("First Name from request: " + updatedUser.getFirstName());
        System.out.println("Last Name from request: " + updatedUser.getLastName());
        System.out.println("Headline from request: " + updatedUser.getHeadline());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        System.out.println("Before update - DB has:");
        System.out.println("First Name: " + user.getFirstName());
        System.out.println("Last Name: " + user.getLastName());

        // UPDATE FIELDS
        // ✅ ONLY UPDATE IF NOT NULL

        if (updatedUser.getFirstName() != null && !updatedUser.getFirstName().isBlank()) {
            user.setFirstName(updatedUser.getFirstName());
        }

        if (updatedUser.getLastName() != null && !updatedUser.getLastName().isBlank()) {
            user.setLastName(updatedUser.getLastName());
        }

        if (updatedUser.getAbout() != null) {
            user.setAbout(updatedUser.getAbout());
        }

        if (updatedUser.getHeadline() != null) {
            user.setHeadline(updatedUser.getHeadline());
        }

        if (updatedUser.getPhone() != null) {
            user.setPhone(updatedUser.getPhone());
        }

        if (updatedUser.getLocation() != null) {
            user.setLocation(updatedUser.getLocation());
        }

        if (updatedUser.getLinkedin() != null) {
            user.setLinkedin(updatedUser.getLinkedin());
        }

        if (updatedUser.getGithub() != null) {
            user.setGithub(updatedUser.getGithub());
        }

        if (updatedUser.getWebsite() != null) {
            user.setWebsite(updatedUser.getWebsite());
        }

        if (updatedUser.getSkills() != null) {
            user.setSkills(updatedUser.getSkills());
        }

        User savedUser = userRepository.save(user);

        System.out.println("After update - DB now has:");
        System.out.println("First Name: " + savedUser.getFirstName());
        System.out.println("Last Name: " + savedUser.getLastName());
        System.out.println("=== DEBUG END ===");

        return ResponseEntity.ok(savedUser);
    }

    // ---------------- UPDATED: PROFILE IMAGE UPLOAD ----------------
    @PostMapping("/upload-profile-image")
    public ResponseEntity<Map<String, String>> uploadProfileImage(
            @RequestParam("profileImage") MultipartFile file,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Create uploads directory if it doesn't exist
            Path uploadsDir = Paths.get("uploads");
            if (!Files.exists(uploadsDir)) {
                Files.createDirectories(uploadsDir);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String fileName = UUID.randomUUID().toString() + fileExtension;
            Path filePath = uploadsDir.resolve(fileName);

            // Save file
            Files.copy(file.getInputStream(), filePath);

            // Update user
            user.setProfileImageUrl("uploads/" + fileName);
            userRepository.save(user);

            // Return response
            Map<String, String> response = new HashMap<>();
            response.put("profileImageUrl", "uploads/" + fileName);
            response.put("message", "Profile image uploaded successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload profile image: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    // ---------------- UPDATED: RESUME UPLOAD ----------------
    @PostMapping("/upload-resume")
    public ResponseEntity<Map<String, String>> uploadResume(
            @RequestParam("resume") MultipartFile file,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Create uploads directory if it doesn't exist
            Path uploadsDir = Paths.get("uploads");
            if (!Files.exists(uploadsDir)) {
                Files.createDirectories(uploadsDir);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String fileName = UUID.randomUUID().toString() + fileExtension;
            Path filePath = uploadsDir.resolve(fileName);

            // Save file
            Files.copy(file.getInputStream(), filePath);

            // Update user
            user.setResumeUrl("uploads/" + fileName);
            user.setResumeFileName(originalFilename != null ? originalFilename : fileName);
            userRepository.save(user);

            // Return response
            Map<String, String> response = new HashMap<>();
            response.put("resumeUrl", "uploads/" + fileName);
            response.put("resumeFileName", user.getResumeFileName());
            response.put("message", "Resume uploaded successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload resume: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    // ---------------- NEW: REMOVE RESUME ----------------
    @DeleteMapping("/remove-resume")
    public ResponseEntity<Map<String, String>> removeResume(
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String resumeUrlPath = user.getResumeUrl();
            if (resumeUrlPath != null && !resumeUrlPath.trim().isEmpty()) {
                try {
                    String fileName = resumeUrlPath;
                    if (fileName.startsWith("uploads/")) {
                        fileName = fileName.substring("uploads/".length());
                    }
                    Path filePath = Paths.get("uploads/" + fileName);
                    Files.deleteIfExists(filePath);
                } catch (Exception e) {
                    System.out.println("Warning: Could not delete resume file: " + e.getMessage());
                }
            }

            user.setResumeUrl(null);
            user.setResumeFileName(null);
            userRepository.save(user);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Resume removed successfully");
            response.put("resumeUrl", null);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to remove resume: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    // ---------------- NEW: REMOVE PROFILE IMAGE ----------------
    @DeleteMapping("/remove-profile-image")
    public ResponseEntity<Map<String, String>> removeProfileImage(
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String profileUrl = user.getProfileImageUrl();
            if (profileUrl != null && !profileUrl.trim().isEmpty()) {
                try {
                    String fileName = profileUrl;
                    if (fileName.startsWith("uploads/")) {
                        fileName = fileName.substring("uploads/".length());
                    }
                    Path filePath = Paths.get("uploads/" + fileName);
                    Files.deleteIfExists(filePath);
                } catch (Exception e) {
                    System.out.println("Warning: Could not delete file: " + e.getMessage());
                }
            }

            user.setProfileImageUrl(null);
            userRepository.save(user);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Profile image removed successfully");
            response.put("profileImageUrl", null);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to remove profile image: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    // ---------------- UPDATED: BACKGROUND IMAGE UPLOAD ----------------
    @PostMapping("/upload-background-image")
    public ResponseEntity<Map<String, String>> uploadBackgroundImage(
            @RequestParam("backgroundImage") MultipartFile file,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Create uploads directory if it doesn't exist
            Path uploadsDir = Paths.get("uploads");
            if (!Files.exists(uploadsDir)) {
                Files.createDirectories(uploadsDir);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String fileName = UUID.randomUUID().toString() + fileExtension;
            Path filePath = uploadsDir.resolve(fileName);

            // Save file
            Files.copy(file.getInputStream(), filePath);

            // Update user with backgroundImageUrl field
            user.setBackgroundImageUrl("uploads/" + fileName);
            userRepository.save(user);

            // Return response
            Map<String, String> response = new HashMap<>();
            response.put("backgroundImageUrl", "uploads/" + fileName);
            response.put("message", "Background image uploaded successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload background image: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    // ---------------- NEW: REMOVE BACKGROUND IMAGE ----------------
    @DeleteMapping("/remove-background-image")
    public ResponseEntity<Map<String, String>> removeBackgroundImage(
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Check if user has a background image (handle if field is null)
            String backgroundUrl = user.getBackgroundImageUrl();
            if (backgroundUrl != null && !backgroundUrl.trim().isEmpty()) {
                // Optional: Delete the file from storage
                try {
                    String fileName = backgroundUrl;
                    if (fileName.startsWith("uploads/")) {
                        fileName = fileName.substring("uploads/".length());
                    }
                    Path filePath = Paths.get("uploads/" + fileName);
                    Files.deleteIfExists(filePath);
                } catch (Exception e) {
                    // Log but continue - it's okay if file deletion fails
                    System.out.println("Warning: Could not delete file: " + e.getMessage());
                }
            }

            // Always clear the background image URL (even if it was null/empty)
            user.setBackgroundImageUrl(null);
            userRepository.save(user);

            // Return success response
            Map<String, String> response = new HashMap<>();
            response.put("message", "Background image removed successfully");
            response.put("backgroundImageUrl", null);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace(); // Add this to see the full error in console
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to remove background image: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    // ---------------- COVER LETTER UPLOAD ----------------
    @PostMapping("/upload-cover-letter")
    public ResponseEntity<Map<String, String>> uploadCoverLetter(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            // Validate user exists
            userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Validate file type
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            }

            if (!fileExtension.matches("\\.(pdf|doc|docx|txt)")) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Invalid file type. Only PDF, DOC, DOCX, and TXT are allowed.");
                return ResponseEntity.status(400).body(errorResponse);
            }

            // Validate file size (5MB max)
            if (file.getSize() > 5 * 1024 * 1024) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "File too large. Maximum size is 5MB.");
                return ResponseEntity.status(400).body(errorResponse);
            }

            // Create uploads directory if it doesn't exist
            Path uploadsDir = Paths.get("uploads");
            if (!Files.exists(uploadsDir)) {
                Files.createDirectories(uploadsDir);
            }

            // Generate unique filename
            String fileName = "cover_" + UUID.randomUUID().toString() + fileExtension;
            Path filePath = uploadsDir.resolve(fileName);

            // Save file
            Files.copy(file.getInputStream(), filePath);

            // Return response
            Map<String, String> response = new HashMap<>();
            response.put("url", "uploads/" + fileName);
            response.put("coverLetterUrl", "uploads/" + fileName);
            response.put("message", "Cover letter uploaded successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload cover letter: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * GET /api/users/dashboard-stats — Get dashboard statistics for current user
     */
    @GetMapping("/dashboard-stats")
    public ResponseEntity<?> getDashboardStats(
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Get applications
            List<Application> applications = applicationRepository.findByUser(user);
            long appliedJobs = applications.size();
            long interviews = applications.stream()
                    .filter(a -> "INTERVIEW".equals(a.getStatus()))
                    .count();
            long offers = applications.stream()
                    .filter(a -> "OFFERED".equals(a.getStatus()) || "ACCEPTED".equals(a.getStatus()))
                    .count();

            // Get saved jobs count
            long savedJobs = savedJobRepository.countByUser(user);

            // Calculate profile completion
            int completion = calculateProfileCompletion(user);

            Map<String, Object> stats = new HashMap<>();
            stats.put("appliedJobs", appliedJobs);
            stats.put("savedJobs", savedJobs);
            stats.put("interviews", interviews);
            stats.put("offers", offers);
            stats.put("profileCompletion", completion);

            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get dashboard stats",
                    "message", e.getMessage()
            ));
        }
    }

    private int calculateProfileCompletion(User user) {
        int score = 0;
        if (user.getFirstName() != null && !user.getFirstName().isEmpty()) score += 10;
        if (user.getLastName() != null && !user.getLastName().isEmpty()) score += 5;
        if (user.getHeadline() != null && !user.getHeadline().isEmpty()) score += 10;
        if (user.getAbout() != null && !user.getAbout().isEmpty()) score += 15;
        if (user.getSkills() != null && !user.getSkills().isEmpty()) score += 15;
        if (user.getPhone() != null && !user.getPhone().isEmpty()) score += 10;
        if (user.getLocation() != null && !user.getLocation().isEmpty()) score += 10;
        if (user.getResumeUrl() != null && !user.getResumeUrl().isEmpty()) score += 15;
        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) score += 10;
        return Math.min(score, 100);
    }
}