//package com.example.jobportal.controller;
//
//import com.example.jobportal.model.Certification;
//import com.example.jobportal.model.User;
//import com.example.jobportal.repository.UserRepository;
//import com.example.jobportal.security.JwtUtil;
//import com.example.jobportal.service.CertificationService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/certifications")
//@RequiredArgsConstructor
//public class CertificationController {
//
//    private final CertificationService certificationService;
//    private final UserRepository userRepository;
//    private final JwtUtil jwtUtil;
//
//    // ✅ ADD certification
//    @PostMapping
//    public ResponseEntity<Certification> addCertification(
//            @RequestBody Certification certification,
//            @RequestHeader("Authorization") String authHeader
//    ) {
//        String token = authHeader.replace("Bearer ", "");
//        String email = jwtUtil.extractEmail(token);
//
//        User user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        certification.setUser(user);
//
//        return ResponseEntity.ok(certificationService.saveCertification(certification));
//    }
//
//    // ✅ GET all certifications for logged-in user
//    @GetMapping
//    public ResponseEntity<List<Certification>> getCertifications(
//            @RequestHeader("Authorization") String authHeader
//    ) {
//        String token = authHeader.replace("Bearer ", "");
//        String email = jwtUtil.extractEmail(token);
//
//        User user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        return ResponseEntity.ok(certificationService.getCertificationByUser(user));
//    }
//
//    // ✅ DELETE certification
//    @DeleteMapping("/{id}")
//    public ResponseEntity<?> deleteCertification(@PathVariable Long id) {
//        certificationService.deleteCertification(id);
//        return ResponseEntity.ok("Certification deleted");
//    }
//
//}


package com.example.jobportal.controller;

import com.example.jobportal.model.Certification;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.CertificationRepository;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.security.JwtUtil;
import com.example.jobportal.service.CertificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/certifications")
@RequiredArgsConstructor
public class CertificationController {

    private final CertificationService certificationService;
    private final CertificationRepository certificationRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    // ✅ ADD certification
    @PostMapping
    public ResponseEntity<Certification> addCertification(
            @RequestBody Certification certification,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        certification.setUser(user);

        return ResponseEntity.ok(certificationService.saveCertification(certification));
    }

    // ✅ GET all certifications for logged-in user
    @GetMapping
    public ResponseEntity<List<Certification>> getCertifications(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(certificationService.getCertificationByUser(user));
    }

    // ✅ DELETE certification (with ownership check)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCertification(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Certification existingCert = certificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Certification not found with id: " + id));

        if (!existingCert.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to delete this certification");
        }

        certificationService.deleteCertification(id);
        return ResponseEntity.ok("Certification deleted");
    }

    // ✅ UPDATE certification
    @PutMapping("/{id}")
    public ResponseEntity<Certification> updateCertification(
            @PathVariable Long id,
            @RequestBody Certification certification,
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Find existing certification
        Certification existingCert = certificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Certification not found"));

        // Verify ownership
        if (!existingCert.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).build();
        }

        // Update fields
        existingCert.setName(certification.getName());
        existingCert.setIssuer(certification.getIssuer());
        existingCert.setIssueDate(certification.getIssueDate());
        existingCert.setExpiryDate(certification.getExpiryDate());
        existingCert.setCredentialId(certification.getCredentialId());
        existingCert.setCredentialUrl(certification.getCredentialUrl());
        existingCert.setYear(certification.getYear()); // Update year field too

        Certification updatedCert = certificationRepository.save(existingCert);
        return ResponseEntity.ok(updatedCert);
    }
}