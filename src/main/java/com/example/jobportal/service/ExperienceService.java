package com.example.jobportal.service;

import com.example.jobportal.model.Experience;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.ExperienceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExperienceService {

    private final ExperienceRepository experienceRepository;

    public Experience saveExperience(Experience experience) {
        return experienceRepository.save(experience);
    }

    public List<Experience> getExperienceByUser(User user) {
        return experienceRepository.findByUser(user);
    }

    public void deleteExperience(Long id) {
        experienceRepository.deleteById(id);
    }

//    public Experience getById(Long id) {
//        return experienceRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Experience not found"));
//    }

    public Optional<Experience> getExperienceById(Long id) {
        return experienceRepository.findById(id);
    }

}

