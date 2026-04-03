//package com.example.jobportal.service;
//
//import com.example.jobportal.model.Job;
//import com.example.jobportal.repository.JobRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class JobService {
//
//    private final JobRepository jobRepository;
//
//    public Job createJob(Job job) {
//        return jobRepository.save(job);
//    }
//
//    public Job updateJob(Long jobId, Job updatedJob) {
//
//        Job job = getJobById(jobId);
//
//        job.setTitle(updatedJob.getTitle());
//        job.setDescription(updatedJob.getDescription());
//        job.setLocation(updatedJob.getLocation());
//        job.setSalary(updatedJob.getSalary());
//        job.setJobType(updatedJob.getJobType());
//        job.setExperienceLevel(updatedJob.getExperienceLevel());
//        job.setPublic(updatedJob.isPublic());
//
//        return jobRepository.save(job);
//    }
//
//    public void deleteJob(Long jobId) {
//        jobRepository.deleteById(jobId);
//    }
//
//    public Job getJobById(Long id) {
//        return jobRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Job not found"));
//    }
//
//    public List<Job> searchJobs(String keyword, String location) {
//        return jobRepository.findByTitleContainingAndLocationContaining(keyword, location);
//    }
//
//    public List<Job> getAllJobs() {
//        return jobRepository.findAll();
//    }
//}

//package com.example.jobportal.service;
//
//import com.example.jobportal.model.Job;
//import com.example.jobportal.model.User;
//import com.example.jobportal.repository.JobRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class JobService {
//
//    private final JobRepository jobRepository;
//
//    public Job saveJob(Job job) {
//        return jobRepository.save(job);
//    }
//
//    public Job updateJob(Long jobId, Job jobDetails) {
//        Job job = jobRepository.findById(jobId)
//                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));
//
//        // Update fields
//        job.setTitle(jobDetails.getTitle());
//        job.setDescription(jobDetails.getDescription());
//        job.setLocation(jobDetails.getLocation());
//        job.setJobType(jobDetails.getJobType());
//        job.setSalary(jobDetails.getSalary());
//        job.setExperienceLevel(jobDetails.getExperienceLevel());
//        job.setPublic(jobDetails.isPublic());
//
//        if (jobDetails.getCompany() != null) {
//            job.setCompany(jobDetails.getCompany());
//        }
//
//        return jobRepository.save(job);
//    }
//
//    public void deleteJob(Long jobId) {
//        jobRepository.deleteById(jobId);
//    }
//
//    public Job getJobById(Long jobId) {
//        return jobRepository.findById(jobId)
//                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));
//    }
//
//    public List<Job> getJobsByEmployer(User employer) {
//        return jobRepository.findByEmployer(employer);
//    }
//
//    public long countJobsByEmployer(User employer) {
//        return jobRepository.countByEmployer(employer);
//    }
//
//    public List<Job> searchJobs(String keyword, String location) {
//        if (keyword == null) keyword = "";
//        if (location == null) location = "";
//        return jobRepository.findByTitleContainingAndLocationContaining(keyword, location);
//    }
//
//    public List<Job> getAllPublicJobs() {
//        return jobRepository.findByIsPublicTrue();
//    }
//
//    // Add this method to JobService.java
//    public List<Job> getAllJobs() {
//        return jobRepository.findAll(); // Returns ALL jobs (public and private)
//    }
//}

package com.example.jobportal.service;

import com.example.jobportal.model.Company;
import com.example.jobportal.model.Job;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.CompanyRepository;
import com.example.jobportal.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository; // ✅ ADD THIS

    public Job saveJob(Job job) {

        // ✅ FIX: save company first if present
        if (job.getCompany() != null) {
            Company incomingCompany = job.getCompany();

            Company company = companyRepository.findAll()
                    .stream()
                    .filter(c -> c.getName().equalsIgnoreCase(incomingCompany.getName()))
                    .findFirst()
                    .orElseGet(() -> companyRepository.save(incomingCompany));

            job.setCompany(company);
        }

        return jobRepository.save(job);
    }

    public Job updateJob(Long jobId, Job jobDetails) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));

        // Update fields
        job.setTitle(jobDetails.getTitle());
        job.setDescription(jobDetails.getDescription());
        job.setLocation(jobDetails.getLocation());
        job.setJobType(jobDetails.getJobType());
        job.setSalary(jobDetails.getSalary());
        job.setRequirements(jobDetails.getRequirements()); // ✅ ADD
        job.setExperienceLevel(jobDetails.getExperienceLevel());
        job.setPublic(jobDetails.isPublic());

        // ✅ FIX: handle company correctly
        if (jobDetails.getCompany() != null) {
            Company incomingCompany = jobDetails.getCompany();

            Company company = companyRepository.findAll()
                    .stream()
                    .filter(c -> c.getName().equalsIgnoreCase(incomingCompany.getName()))
                    .findFirst()
                    .orElseGet(() -> companyRepository.save(incomingCompany));

            job.setCompany(company);
        }

        return jobRepository.save(job);
    }

    public void deleteJob(Long jobId) {
        jobRepository.deleteById(jobId);
    }

    public Job getJobById(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));
    }

    public List<Job> getJobsByEmployer(User employer) {
        return jobRepository.findByEmployer(employer);
    }

    public long countJobsByEmployer(User employer) {
        return jobRepository.countByEmployer(employer);
    }

    public List<Job> searchJobs(String keyword, String location) {
        if (keyword == null) keyword = "";
        if (location == null) location = "";
        return jobRepository.findByTitleContainingAndLocationContaining(keyword, location);
    }

    public List<Job> getAllPublicJobs() {
        return jobRepository.findByIsPublicTrue();
    }

    // Add this method to JobService.java
    public List<Job> getAllJobs() {
        return jobRepository.findAll(); // Returns ALL jobs (public and private)
    }

    public List<Job> getJobsByJobType(String jobType) {
        return jobRepository.findByJobType(jobType);
    }

    public List<Job> getJobsByExperienceLevel(String experienceLevel) {
        return jobRepository.findByExperienceLevel(experienceLevel);
    }

    public List<Job> getJobsByJobTypeAndExperienceLevel(String jobType, String experienceLevel) {
        return jobRepository.findByJobTypeAndExperienceLevel(jobType, experienceLevel);
    }

}
