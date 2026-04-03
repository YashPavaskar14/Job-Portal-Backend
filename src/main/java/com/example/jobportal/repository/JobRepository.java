//package com.example.jobportal.repository;
//
//import com.example.jobportal.model.Job;
//import com.example.jobportal.model.User;
//import org.springframework.data.jpa.repository.JpaRepository;
//import java.util.List;
//
//public interface JobRepository extends JpaRepository<Job, Long> {
//    List<Job> findByTitleContainingAndLocationContaining(String title, String location);
//
//    // Find jobs by employer ID
//    List<Job> findByEmployerId(Long employerId);
//
//    // OR if you have a relationship
//    List<Job> findByEmployer(User employer);
//}

package com.example.jobportal.repository;

import com.example.jobportal.model.Job;
import com.example.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByTitleContainingAndLocationContaining(String title, String location);

    // Find jobs by employer
    List<Job> findByEmployer(User employer);

    // Find jobs by employer ID
    List<Job> findByEmployerId(Long employerId);

    // Count jobs by employer
    long countByEmployer(User employer);

    // Find public jobs
    List<Job> findByIsPublicTrue();

    // Find jobs by company
    List<Job> findByCompanyId(Long companyId);


    // ✅ ADD THESE
    List<Job> findByJobType(String jobType);

    List<Job> findByExperienceLevel(String experienceLevel);


    List<Job> findByJobTypeAndExperienceLevel(String jobType, String experienceLevel);


    int countByCompanyId(Long companyId);
}