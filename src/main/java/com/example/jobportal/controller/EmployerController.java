//package com.example.jobportal.controller;
//
//import com.example.jobportal.model.Application;
//import com.example.jobportal.model.Job;
//import com.example.jobportal.service.ApplicationService;
//import com.example.jobportal.service.JobService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/employer")
//@RequiredArgsConstructor
//public class EmployerController {
//
//    private final JobService jobService;
//    private final ApplicationService applicationService;
//
//    // Update job
//    @PutMapping("/jobs/{jobId}")
//    public Job updateJob(
//            @PathVariable Long jobId,
//            @RequestBody Job job) {
//        return jobService.updateJob(jobId, job);
//    }
//
//    // Delete job
//    @DeleteMapping("/jobs/{jobId}")
//    public String deleteJob(@PathVariable Long jobId) {
//        jobService.deleteJob(jobId);
//        return "Job deleted successfully";
//    }
//
//    // View applicants for a job
//    @GetMapping("/jobs/{jobId}/applications")
//    public List<Application> viewApplicants(@PathVariable Long jobId) {
//        return applicationService.getApplicationsByJob(jobId);
//    }
//
//    // Update application status
//    @PutMapping("/applications/{applicationId}")
//    public String updateApplicationStatus(
//            @PathVariable Long applicationId,
//            @RequestParam String status) {
//        applicationService.updateStatus(applicationId, status);
//        return "Application status updated";
//    }
//}


package com.example.jobportal.controller;

import com.example.jobportal.model.Application;
import com.example.jobportal.model.Company;
import com.example.jobportal.model.Job;
import com.example.jobportal.model.User;
import com.example.jobportal.service.ApplicationService;
import com.example.jobportal.service.JobService;
import com.example.jobportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
//import com.example.jobportal.service.CompanyService;




import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employer")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8081")
@PreAuthorize("hasRole('EMPLOYER')")
public class EmployerController {

    private final JobService jobService;
    private final ApplicationService applicationService;
    private final UserService userService;
//    private final CompanyService companyService;


    // ✅ GET all jobs for current employer
    @GetMapping("/jobs")
    public ResponseEntity<?> getEmployerJobs() {
        try {
            // Get current authenticated user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName(); // Get email from authentication

            // Get current user
            User employer = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Get jobs for this employer
            List<Job> jobs = jobService.getJobsByEmployer(employer);

            return ResponseEntity.ok(jobs);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get jobs",
                    "message", e.getMessage()
            ));
        }
    }

    // ✅ POST create new job
    @PostMapping("/jobs")
    public ResponseEntity<?> createJob(@RequestBody Job job) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();

            User employer = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            job.setEmployer(employer);

            // ✅ Company will be handled in JobService now
            Job savedJob = jobService.saveJob(job);

            // ✅ Auto-link employer to company if not already linked
            if (employer.getCompany() == null && savedJob.getCompany() != null) {
                employer.setCompany(savedJob.getCompany());
                userService.saveUser(employer);
            }

            return ResponseEntity.ok(savedJob);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to create job",
                    "message", e.getMessage()
            ));
        }
    }




    // ✅ GET job by ID
    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<?> getJobById(@PathVariable("jobId") Long jobId) {
        try {
            Job job = jobService.getJobById(jobId);
            return ResponseEntity.ok(job);
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of(
                    "error", "Job not found",
                    "message", e.getMessage()
            ));
        }
    }

    // ✅ PUT update job
    @PutMapping("/jobs/{jobId}")
    public ResponseEntity<?> updateJob(
            @PathVariable("jobId") Long jobId,
            @RequestBody Job job) {
        try {
            // Get current authenticated user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();

            // Get current user
            User employer = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Set employer for the job
            job.setEmployer(employer);
            job.setId(jobId);

            Job updatedJob = jobService.updateJob(jobId, job);
            return ResponseEntity.ok(updatedJob);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to update job",
                    "message", e.getMessage()
            ));
        }
    }

    // ✅ DELETE job
    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<?> deleteJob(@PathVariable("jobId") Long jobId) {
        try {
            jobService.deleteJob(jobId);
            return ResponseEntity.ok(Map.of(
                    "message", "Job deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to delete job",
                    "message", e.getMessage()
            ));
        }
    }

    // ✅ GET all applications for current employer
    @GetMapping("/applications")
    public ResponseEntity<?> getEmployerApplications() {
        try {
            // Get current authenticated user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();

            // Get current user
            User employer = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Get applications for employer's jobs
            List<Application> applications = applicationService.getApplicationsByEmployer(employer);

            return ResponseEntity.ok(applications);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get applications",
                    "message", e.getMessage()
            ));
        }
    }

    // ✅ GET applications for specific job
    @GetMapping("/jobs/{jobId}/applications")
    public ResponseEntity<?> viewApplicants(@PathVariable("jobId") Long jobId) {
        try {
            List<Application> applications = applicationService.getApplicationsByJob(jobId);
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get applications",
                    "message", e.getMessage()
            ));
        }
    }

    // ✅ PUT update application status
    @PutMapping("/applications/{applicationId}")
    public ResponseEntity<?> updateApplicationStatus(
            @PathVariable("applicationId") Long applicationId,
            @RequestBody Map<String, Object> request) {
        try {
            String status = (String) request.get("status");

            // If status is OFFERED, also save offer details
            if ("OFFERED".equals(status)) {
                String offerMessage = request.get("offerMessage") != null
                        ? request.get("offerMessage").toString() : null;
                Double offerSalary = request.get("offerSalary") != null
                        ? Double.valueOf(request.get("offerSalary").toString()) : null;

                Application app = applicationService.sendOffer(applicationId, offerMessage, offerSalary);
                return ResponseEntity.ok(Map.of(
                        "message", "Offer sent to candidate",
                        "status", app.getStatus(),
                        "applicationId", app.getId()
                ));
            }

            applicationService.updateStatus(applicationId, status);
            return ResponseEntity.ok(Map.of(
                    "message", "Application status updated to " + status
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to update application",
                    "message", e.getMessage()
            ));
        }
    }

    // ✅ GET candidate profile (for employer to view applicant details)
    @GetMapping("/candidate/{userId}")
    public ResponseEntity<?> getCandidateProfile(@PathVariable("userId") Long userId) {
        try {
            User candidate = userService.getUserById(userId);
            if (candidate == null) {
                return ResponseEntity.status(404).body(Map.of(
                        "error", "User not found"
                ));
            }
            return ResponseEntity.ok(candidate);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get candidate profile",
                    "message", e.getMessage()
            ));
        }
    }

    // ✅ GET employer stats
    @GetMapping("/stats")
    public ResponseEntity<?> getEmployerStats() {
        try {
            // Get current authenticated user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();

            // Get current user
            User employer = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Get stats
            long totalJobs = jobService.countJobsByEmployer(employer);
            long totalApplications = applicationService.countApplicationsByEmployer(employer);
            long activeCandidates = applicationService.countActiveCandidatesByEmployer(employer);

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalJobs", totalJobs);
            stats.put("totalApplications", totalApplications);
            stats.put("activeCandidates", activeCandidates);

            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get stats",
                    "message", e.getMessage()
            ));
        }
    }
}