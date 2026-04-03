//package com.example.jobportal.service;
//
//import com.example.jobportal.dto.AuthResponse;
//import com.example.jobportal.dto.LoginRequest;
//import com.example.jobportal.dto.RegisterRequest;
//import com.example.jobportal.model.Role;
//import com.example.jobportal.model.User;
//import com.example.jobportal.repository.UserRepository;
//import com.example.jobportal.security.JwtUtil;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//public class AuthService {
//
//    private final UserRepository userRepository;
//    private final JwtUtil jwtUtil;
//
//    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//
//    // ✅ REGISTER (UNCHANGED LOGIC)
//    public User register(RegisterRequest request) {
//
//        User user = new User();
//        user.setEmail(request.getEmail());
//        user.setFirstName(request.getFirstName());
//        user.setLastName(request.getLastName());
//        user.setPassword(passwordEncoder.encode(request.getPassword()));
//        user.setRole(Role.USER);
//
//
//
//        return userRepository.save(user);
//    }
//
//    // ✅ LOGIN WITH JWT
//    public AuthResponse login(LoginRequest request) {
//
//        User user = userRepository.findByEmail(request.getEmail())
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
//            throw new RuntimeException("Invalid credentials");
//        }
//
//        // 🔐 Generate JWT
//        String token = jwtUtil.generateToken(user.getEmail());
//
//        return new AuthResponse(
//                token,
//                user.getId(),
//                user.getEmail()
//
//        );
//    }
//
//    // ✅ CHANGE PASSWORD (UNCHANGED)
//    public void changePassword(String email, String newPassword) {
//
//        User user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        user.setPassword(passwordEncoder.encode(newPassword));
//        userRepository.save(user);
//    }
//}

package com.example.jobportal.service;

import com.example.jobportal.dto.AuthResponse;
import com.example.jobportal.dto.LoginRequest;
import com.example.jobportal.dto.RegisterRequest;
import com.example.jobportal.model.Company;
import com.example.jobportal.model.Role;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.CompanyRepository;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    // ✅ REGISTER WITH EMAIL VERIFICATION
    public User register(RegisterRequest request) {
        // Check if user exists
        java.util.Optional<User> existingUserOpt = userRepository.findByEmail(request.getEmail());
        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            // If user exists but is NOT verified, allow re-registration
            if (!Boolean.TRUE.equals(existingUser.getEmailVerified())) {
                existingUser.setFirstName(request.getFirstName());
                existingUser.setLastName(request.getLastName());
                existingUser.setPassword(passwordEncoder.encode(request.getPassword()));

                String roleStr = request.getRole();
                if (roleStr != null && !roleStr.isEmpty()) {
                    existingUser.setRole(Role.valueOf(roleStr.toUpperCase()));
                }

                // Auto-create Company for EMPLOYER re-registration
                if (existingUser.getRole() == Role.EMPLOYER
                        && existingUser.getCompany() == null
                        && request.getCompanyName() != null
                        && !request.getCompanyName().isBlank()) {
                    Company company = Company.builder()
                            .name(request.getCompanyName())
                            .build();
                    Company savedCompany = companyRepository.save(company);
                    existingUser.setCompany(savedCompany);
                    log.info("Auto-created company '{}' for re-registering employer: {}", savedCompany.getName(), existingUser.getEmail());
                }

                // Generate new verification token
                String verificationToken = UUID.randomUUID().toString();
                existingUser.setVerificationToken(verificationToken);
                User savedUser = userRepository.save(existingUser);

                // Resend verification email
                try {
                    emailService.sendVerificationEmail(savedUser.getEmail(), savedUser.getFirstName(), verificationToken);
                    log.info("Verification email re-sent to unverified user: {}", savedUser.getEmail());
                } catch (Exception e) {
                    log.error("Failed to send verification email to {}: {}", savedUser.getEmail(), e.getMessage(), e);
                }
                return savedUser;
            }
            throw new RuntimeException("User already exists");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Set role from request (default to USER if not provided)
        String roleStr = request.getRole();
        if (roleStr == null || roleStr.isEmpty()) {
            user.setRole(Role.USER);
        } else {
            user.setRole(Role.valueOf(roleStr.toUpperCase()));
        }

        // Email verification
        user.setEmailVerified(false);
        String verificationToken = UUID.randomUUID().toString();
        user.setVerificationToken(verificationToken);

        User savedUser = userRepository.save(user);

        // Auto-create Company for EMPLOYER registration
        if (savedUser.getRole() == Role.EMPLOYER && request.getCompanyName() != null && !request.getCompanyName().isBlank()) {
            Company company = Company.builder()
                    .name(request.getCompanyName())
                    .build();
            Company savedCompany = companyRepository.save(company);
            savedUser.setCompany(savedCompany);
            userRepository.save(savedUser);
            log.info("Auto-created company '{}' for employer: {}", savedCompany.getName(), savedUser.getEmail());
        }

        // Send verification email
        try {
            emailService.sendVerificationEmail(user.getEmail(), user.getFirstName(), verificationToken);
            log.info("Verification email sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            // Don't fail registration if email sending fails
            log.error("Failed to send verification email to {}: {}", user.getEmail(), e.getMessage(), e);
        }

        return savedUser;
    }

    // ✅ LOGIN - SPECIFIC ERROR MESSAGES
    public AuthResponse login(LoginRequest request) {
        java.util.Optional<User> userOpt = userRepository.findByEmail(request.getEmail());

        if (userOpt.isEmpty()) {
            throw new RuntimeException("USER_NOT_FOUND");
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("INVALID_PASSWORD");
        }

        // Check email verification
        if (!Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new RuntimeException("EMAIL_NOT_VERIFIED");
        }

        // Generate JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return new AuthResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getRole().name(),
                user.getCompany() != null ? user.getCompany().getId() : null
        );
    }

    // ✅ VERIFY EMAIL
    public boolean verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            return true; // Already verified
        }

        user.setEmailVerified(true);
        user.setVerificationToken(null); // Clear token after use
        userRepository.save(user);
        return true;
    }

    // ✅ RESEND VERIFICATION EMAIL
    public void resendVerification(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with email: " + email));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new RuntimeException("Email is already verified");
        }

        // Generate new token
        String verificationToken = UUID.randomUUID().toString();
        user.setVerificationToken(verificationToken);
        userRepository.save(user);

        emailService.sendVerificationEmail(user.getEmail(), user.getFirstName(), verificationToken);
    }

    // ✅ CHANGE PASSWORD
    public void changePassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}