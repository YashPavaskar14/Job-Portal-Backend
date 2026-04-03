//package com.example.jobportal.repository;
//
//import com.example.jobportal.model.Application;
//import com.example.jobportal.model.Job;
//import com.example.jobportal.model.User;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.List;
//
//public interface ApplicationRepository extends JpaRepository<Application, Long> {
//
//    // Track all applications of a user
//    List<Application> findByUser(User user);
//
//    // Employer: view all applications for a job
//    List<Application> findByJob(Job job);
//
//    // Check if user already applied to a job
//    boolean existsByUserAndJob(User user, Job job);
//}

package com.example.jobportal.repository;

import com.example.jobportal.model.Application;
import com.example.jobportal.model.Job;
import com.example.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // Your existing methods
    List<Application> findByJob(Job job);

    List<Application> findByUser(User user);

    boolean existsByUserAndJob(User user, Job job);

    // ✅ ADD THESE NEW METHODS FOR EMPLOYER DASHBOARD:

    /**
     * Find applications for a list of jobs
     */
    List<Application> findByJobIn(List<Job> jobs);

    /**
     * Count applications for a list of jobs
     */
    long countByJobIn(List<Job> jobs);

    /**
     * Count applications with specific statuses for a list of jobs
     */
    long countByJobInAndStatusIn(List<Job> jobs, List<String> statuses);

    // ✅ Additional method for EmployerController if needed
    List<Application> findByJobId(Long jobId);
}
