package com.example.jobportal.repository;

import com.example.jobportal.model.Certification;
import com.example.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificationRepository extends JpaRepository<Certification, Long> {
    List<Certification> findByUser(User user);

    // Add this if not already there
    Optional<Certification> findById(Long id);
}