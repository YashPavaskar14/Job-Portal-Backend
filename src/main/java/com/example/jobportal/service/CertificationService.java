package com.example.jobportal.service;

import com.example.jobportal.model.Certification;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.CertificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CertificationService {

    private final CertificationRepository certificationRepository;

    public Certification saveCertification(Certification certification) {
        return certificationRepository.save(certification);
    }

    public List<Certification> getCertificationByUser(User user) {
        return certificationRepository.findByUser(user);
    }

    public void deleteCertification(Long id) {
        certificationRepository.deleteById(id);
    }
}