//package com.example.jobportal.service;
//
//import com.example.jobportal.model.Application;
//import com.example.jobportal.model.Job;
//import com.example.jobportal.model.User;
//import com.example.jobportal.repository.ApplicationRepository;
//import com.example.jobportal.repository.JobRepository;
//import com.example.jobportal.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class ApplicationService {
//
//    private final ApplicationRepository applicationRepository;
//    private final UserRepository userRepository;
//    private final JobRepository jobRepository;
//
//    public Application applyJob(Long userId, Long jobId, String resumeUrl, String coverLetter) {
//
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        Job job = jobRepository.findById(jobId)
//                .orElseThrow(() -> new RuntimeException("Job not found"));
//
//        if (applicationRepository.existsByUserAndJob(user, job)) {
//            throw new RuntimeException("Already applied for this job");
//        }
//
//        Application application = new Application();
//        application.setUser(user);
//        application.setJob(job);
//        application.setResumeUrl(resumeUrl);
//        application.setCoverLetter(coverLetter);
//        application.setStatus("APPLIED");
//
//        return applicationRepository.save(application);
//    }
//
//    public List<Application> getApplicationsByJob(Long jobId) {
//
//        Job job = jobRepository.findById(jobId)
//                .orElseThrow(() -> new RuntimeException("Job not found"));
//
//        return applicationRepository.findByJob(job);
//    }
//
//    public void updateStatus(Long applicationId, String status) {
//
//        Application application = applicationRepository.findById(applicationId)
//                .orElseThrow(() -> new RuntimeException("Application not found"));
//
//        application.setStatus(status);
//        applicationRepository.save(application);
//    }
//
//    public List<Application> getApplicationsByUser(Long userId) {
//
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        return applicationRepository.findByUser(user);
//    }
//
//
//
//
//}


package com.example.jobportal.service;

import com.example.jobportal.model.Application;
import com.example.jobportal.model.Job;
import com.example.jobportal.model.JobAlert;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.ApplicationRepository;
import com.example.jobportal.repository.JobAlertRepository;
import com.example.jobportal.repository.JobRepository;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.util.EmailUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final EmailUtil emailUtil;
    private final JobAlertRepository jobAlertRepository;

    // Your existing methods
    public Application applyJob(Long userId, Long jobId, String resumeUrl, String coverLetter) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (applicationRepository.existsByUserAndJob(user, job)) {
            throw new RuntimeException("Already applied for this job");
        }

        Application application = new Application();
        application.setUser(user);
        application.setJob(job);
        application.setResumeUrl(resumeUrl);
        application.setCoverLetter(coverLetter);
        application.setStatus("APPLIED");

        return applicationRepository.save(application);
    }

    public List<Application> getApplicationsByJob(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        return applicationRepository.findByJob(job);
    }

    public void updateStatus(Long applicationId, String status) {

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        application.setStatus(status);
        applicationRepository.save(application);

        // ✅ Send email notification based on status
        try {
            User applicant = application.getUser();
            Optional<JobAlert> alertPrefs = jobAlertRepository.findByUser(applicant);
            boolean emailEnabled = alertPrefs.map(JobAlert::isEmailEnabled).orElse(true);

            if (emailEnabled && applicant.getEmail() != null) {
                String jobTitle = application.getJob() != null ? application.getJob().getTitle() : "Unknown";
                String companyName = application.getJob() != null && application.getJob().getCompany() != null
                        ? application.getJob().getCompany().getName() : null;

                if ("INTERVIEW".equals(status)) {
                    boolean interviewAlerts = alertPrefs.map(JobAlert::isInterviewReminders).orElse(true);
                    if (interviewAlerts) {
                        emailUtil.sendInterviewNotification(applicant.getEmail(), applicant.getFirstName(), jobTitle, companyName);
                    }
                } else {
                    boolean appUpdates = alertPrefs.map(JobAlert::isApplicationUpdates).orElse(true);
                    if (appUpdates) {
                        emailUtil.sendApplicationStatusUpdate(applicant.getEmail(), applicant.getFirstName(), jobTitle, companyName, status);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Warning: Failed to send status email: " + e.getMessage());
        }
    }

    public List<Application> getApplicationsByUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return applicationRepository.findByUser(user);
    }

    // ✅ ADD THESE NEW METHODS FOR EMPLOYER DASHBOARD:

    /**
     * Get all applications for an employer's jobs
     */
    public List<Application> getApplicationsByEmployer(User employer) {
        // Get all jobs by this employer
        List<Job> employerJobs = jobRepository.findByEmployer(employer);

        // Get applications for these jobs
        return applicationRepository.findByJobIn(employerJobs);
    }

    /**
     * Count total applications for an employer
     */
    public long countApplicationsByEmployer(User employer) {
        List<Job> employerJobs = jobRepository.findByEmployer(employer);
        return applicationRepository.countByJobIn(employerJobs);
    }

    /**
     * Count active candidates (in interview/review process)
     */
    public long countActiveCandidatesByEmployer(User employer) {
        List<Job> employerJobs = jobRepository.findByEmployer(employer);
        return applicationRepository.countByJobInAndStatusIn(
                employerJobs,
                List.of("INTERVIEW", "REVIEWED", "ACCEPTED", "APPLIED")
        );
    }

    // ✅ Helper method to save application (if needed)
    public Application saveApplication(Application application) {
        return applicationRepository.save(application);
    }

    /**
     * Send offer to a candidate (called by employer)
     */
    public Application sendOffer(Long applicationId, String offerMessage, Double offerSalary) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        application.setStatus("OFFERED");
        application.setOfferMessage(offerMessage);
        application.setOfferSalary(offerSalary);
        application.setUserResponse(null);

        Application saved = applicationRepository.save(application);

        // ✅ Send offer email notification
        try {
            User applicant = application.getUser();
            Optional<JobAlert> alertPrefs = jobAlertRepository.findByUser(applicant);
            boolean emailEnabled = alertPrefs.map(JobAlert::isEmailEnabled).orElse(true);
            boolean offerAlerts = alertPrefs.map(JobAlert::isOfferNotifications).orElse(true);

            if (emailEnabled && offerAlerts && applicant.getEmail() != null) {
                String jobTitle = application.getJob() != null ? application.getJob().getTitle() : "Unknown";
                String companyName = application.getJob() != null && application.getJob().getCompany() != null
                        ? application.getJob().getCompany().getName() : null;
                emailUtil.sendOfferNotification(applicant.getEmail(), applicant.getFirstName(), jobTitle, companyName, offerSalary, offerMessage);
            }
        } catch (Exception e) {
            System.out.println("Warning: Failed to send offer email: " + e.getMessage());
        }

        return saved;
    }

    /**
     * User responds to an offer (accept or decline)
     */
    public Application respondToOffer(Long applicationId, Long userId, String response) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        // Verify this application belongs to the user
        if (!application.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: This application does not belong to you");
        }

        // Verify the application has an offer
        if (!"OFFERED".equals(application.getStatus())) {
            throw new RuntimeException("This application does not have a pending offer");
        }

        // Validate response
        if (!"ACCEPTED".equals(response) && !"DECLINED".equals(response)) {
            throw new RuntimeException("Invalid response. Must be ACCEPTED or DECLINED");
        }

        application.setUserResponse(response);
        application.setStatus(response); // Update main status too

        return applicationRepository.save(application);
    }

    /**
     * Get a single application by ID
     */
    public Application getApplicationById(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }
}