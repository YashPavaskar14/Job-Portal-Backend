package com.example.jobportal.service;

import com.example.jobportal.model.Education;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.EducationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EducationService {

    private final EducationRepository educationRepository;

    public Education saveEducation(Education education) {
        return educationRepository.save(education);
    }

    public List<Education> getEducationByUser(User user) {
        return educationRepository.findByUser(user);
    }

    public void deleteEducation(Long id) {
        educationRepository.deleteById(id);
    }

    public Optional<Education> getEducationById(Long id) {
        return educationRepository.findById(id);
    }
}