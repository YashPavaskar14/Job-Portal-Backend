//package com.example.jobportal.controller;
//
//import com.example.jobportal.model.Job;
//import com.example.jobportal.service.JobService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/jobs")
//@RequiredArgsConstructor
//public class JobController {
//
//    private final JobService jobService;
//
//    // Post a new job (Employer/Admin)
//    @PostMapping
//    public Job postJob(@RequestBody Job job) {
//        return jobService.createJob(job);
//    }
//
//    // Search jobs with keyword & location
//    @GetMapping("/search")
//    public List<Job> searchJobs(
//            @RequestParam String keyword,
//            @RequestParam String location) {
//        return jobService.searchJobs(keyword, location);
//    }
//
//    // Get job details
//    @GetMapping("/{id}")
//    public Job getJob(@PathVariable Long id) {
//        return jobService.getJobById(id);
//    }
//
//    @GetMapping
//    public List<Job> getAllJobs() {
//        return jobService.getAllPublicJobs();
//    }
//}


package com.example.jobportal.controller;

import com.example.jobportal.model.Job;
import com.example.jobportal.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    // Post a new job (Employer/Admin)
    @PostMapping
    public Job postJob(@RequestBody Job job) {
        return jobService.saveJob(job);
    }

    // Search/filter jobs
    @GetMapping("/search")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Job> searchJobs(
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) String experienceLevel
    ) {
        if (jobType != null && experienceLevel != null) {
            return jobService.getJobsByJobTypeAndExperienceLevel(jobType, experienceLevel);
        }
        if (jobType != null) {
            return jobService.getJobsByJobType(jobType);
        }
        if (experienceLevel != null) {
            return jobService.getJobsByExperienceLevel(experienceLevel);
        }
        return jobService.getAllPublicJobs();
    }

    // Get job details by ID
    @GetMapping("/{id}")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public org.springframework.http.ResponseEntity<?> getJob(@PathVariable("id") Long id) {
        try {
            Job job = jobService.getJobById(id);
            return org.springframework.http.ResponseEntity.ok(job);
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.status(404).body(
                    java.util.Map.of("error", "Job not found", "message", e.getMessage())
            );
        }
    }

    // Get all public jobs
    @GetMapping
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Job> getAllJobs() {
        return jobService.getAllPublicJobs();
    }
}