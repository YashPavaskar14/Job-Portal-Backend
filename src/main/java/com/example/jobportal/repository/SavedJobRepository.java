package com.example.jobportal.repository;

import com.example.jobportal.model.SavedJob;
import com.example.jobportal.model.Job;
import com.example.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {

    // User: view all saved jobs
    List<SavedJob> findByUser(User user);

    // Avoid duplicate saved jobs
    boolean existsByUserAndJob(User user, Job job);

    // Remove saved job
    void deleteByUserAndJob(User user, Job job);

    // Count saved jobs for a user
    long countByUser(User user);
}
