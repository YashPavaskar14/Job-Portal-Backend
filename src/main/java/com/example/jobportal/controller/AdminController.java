//package com.example.jobportal.controller;
//
//
//import com.example.jobportal.model.Job;
//import com.example.jobportal.model.User;
//import com.example.jobportal.service.JobService;
//import com.example.jobportal.service.UserService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/admin")
//@RequiredArgsConstructor
//public class AdminController {
//
//    private final UserService userService;
//    private final JobService jobService;
//
//    // View all users
//    @GetMapping("/users")
//    public List<User> getAllUsers() {
//        return userService.getAllUsers();
//    }
//
//    // View all jobs
//    @GetMapping("/jobs")
//    public List<Job> getAllJobs() {
//        return jobService.getAllJobs();
//    }
//
//    // Admin reports (basic)
//    @GetMapping("/reports")
//    public String generateReports() {
//        return "Admin report generated: users, jobs, applications";
//    }
//}

package com.example.jobportal.controller;

import com.example.jobportal.model.Job;
import com.example.jobportal.model.User;
import com.example.jobportal.service.JobService;
import com.example.jobportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final JobService jobService;

    // View all users
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // View all jobs
    @GetMapping("/jobs")
    public List<Job> getAllJobs() {
        return jobService.getAllPublicJobs(); // ✅ Changed from getAllJobs to getAllPublicJobs
    }

    // Admin reports (basic)
    @GetMapping("/reports")
    public String generateReports() {
        return "Admin report generated: users, jobs, applications";
    }
}