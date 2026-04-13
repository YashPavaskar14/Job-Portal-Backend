package com.example.jobportal.service;

//import com.example.jobportal.model.Job;
//import com.example.jobportal.model.SavedJob;
//import com.example.jobportal.model.User;
//import com.example.jobportal.repository.JobRepository;
//import com.example.jobportal.repository.SavedJobRepository;
//import com.example.jobportal.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class UserService {
//
//    private final UserRepository userRepository;
//    private final JobRepository jobRepository;
//    private final SavedJobRepository savedJobRepository;
//
//    public User getUserById(Long id) {
//        return userRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//    }
//
//    public User updateProfile(Long id, User updatedUser) {
//
//        User user = getUserById(id);
//
//        user.setSkills(updatedUser.getSkills());
//        user.setCertifications(updatedUser.getCertifications());
//        user.setExperience(updatedUser.getExperience());
//
//        return userRepository.save(user);
//    }
//
//    public void saveJob(Long userId, Long jobId) {
//
//        User user = getUserById(userId);
//        Job job = jobRepository.findById(jobId)
//                .orElseThrow(() -> new RuntimeException("Job not found"));
//
//        if (savedJobRepository.existsByUserAndJob(user, job)) {
//            throw new RuntimeException("Job already saved");
//        }
//
//        SavedJob savedJob = new SavedJob();
//        savedJob.setUser(user);
//        savedJob.setJob(job);
//
//        savedJobRepository.save(savedJob);
//    }
//
//    public List<SavedJob> getSavedJobs(Long userId) {
//        User user = getUserById(userId);
//        return savedJobRepository.findByUser(user);
//    }
//
//    public List<User> getAllUsers() {
//        return userRepository.findAll();
//    }
//}

import com.example.jobportal.model.Job;
import com.example.jobportal.model.SavedJob;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.JobRepository;
import com.example.jobportal.repository.SavedJobRepository;
import com.example.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final SavedJobRepository savedJobRepository;

    // ✅ Directory to store profile photos
    private static final String PROFILE_PHOTO_DIR = "uploads/profile-photos/";

    // ---------------- EXISTING METHODS ----------------

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ✅ FIXED: update ONLY real profile fields
    public User updateProfile(Long id, User updatedUser) {

        User user = getUserById(id);

        // ✅ SAFE UPDATE (NO NULL OVERWRITE)
        if (updatedUser.getAbout() != null)
            user.setAbout(updatedUser.getAbout());

        if (updatedUser.getHeadline() != null)
            user.setHeadline(updatedUser.getHeadline());

        if (updatedUser.getPhone() != null)
            user.setPhone(updatedUser.getPhone());

        if (updatedUser.getLocation() != null)
            user.setLocation(updatedUser.getLocation());

        if (updatedUser.getLinkedin() != null)
            user.setLinkedin(updatedUser.getLinkedin());

        if (updatedUser.getGithub() != null)
            user.setGithub(updatedUser.getGithub());

        if (updatedUser.getWebsite() != null)
            user.setWebsite(updatedUser.getWebsite());

        // 🔥 CRITICAL FIX (ADD THIS LOG)
        System.out.println("Incoming firstName: " + updatedUser.getFirstName());

        // ❗ DO NOT TOUCH firstName if null
        if (updatedUser.getFirstName() != null && !updatedUser.getFirstName().isBlank()) {
            user.setFirstName(updatedUser.getFirstName());
        }

        if (updatedUser.getLastName() != null && !updatedUser.getLastName().isBlank()) {
            user.setLastName(updatedUser.getLastName());
        }

        return userRepository.save(user);
    }

    public void saveJob(Long userId, Long jobId) {

        User user = getUserById(userId);
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (savedJobRepository.existsByUserAndJob(user, job)) {
            throw new RuntimeException("Job already saved");
        }

        SavedJob savedJob = new SavedJob();
        savedJob.setUser(user);
        savedJob.setJob(job);

        savedJobRepository.save(savedJob);
    }

    public List<SavedJob> getSavedJobs(Long userId) {
        User user = getUserById(userId);
        return savedJobRepository.findByUser(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ---------------- PROFILE PHOTO METHOD ----------------

    public String uploadProfilePhoto(Long userId, MultipartFile photo) throws IOException {

        User user = getUserById(userId);

        // Create directory if not exists
        File directory = new File(PROFILE_PHOTO_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        if (photo.isEmpty()) {
            throw new RuntimeException("Photo file is empty");
        }

        // Generate unique filename
        String fileName = UUID.randomUUID() + "_" + photo.getOriginalFilename();
        File destinationFile = new File(PROFILE_PHOTO_DIR + fileName);

        // Save file
        photo.transferTo(destinationFile);

        // ✅ FIXED: correct field name
        user.setProfileImageUrl(destinationFile.getPath());
        userRepository.save(user);

        return "Profile photo uploaded successfully";
    }

    // ✅ ADD THIS METHOD:
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // ✅ Save/update a user entity
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    // ✅ Unsave a job
    @Transactional
    public void unsaveJob(Long userId, Long jobId) {
        User user = getUserById(userId);
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        savedJobRepository.deleteByUserAndJob(user, job);
    }

    // ✅ Toggle save/unsave a job — returns true if saved, false if unsaved
    @Transactional
    public boolean toggleSaveJob(Long userId, Long jobId) {
        User user = getUserById(userId);
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (savedJobRepository.existsByUserAndJob(user, job)) {
            savedJobRepository.deleteByUserAndJob(user, job);
            return false; // unsaved
        } else {
            SavedJob savedJob = new SavedJob();
            savedJob.setUser(user);
            savedJob.setJob(job);
            savedJobRepository.save(savedJob);
            return true; // saved
        }
    }

    // ✅ Get saved job IDs for a user
    public List<Long> getSavedJobIds(Long userId) {
        User user = getUserById(userId);
        return savedJobRepository.findByUser(user).stream()
                .map(sj -> sj.getJob().getId())
                .toList();
    }
}