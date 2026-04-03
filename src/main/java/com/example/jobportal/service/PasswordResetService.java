package com.example.jobportal.service;

import com.example.jobportal.model.PasswordResetToken;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.PasswordResetTokenRepository;
import com.example.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.frontend.url:http://localhost:8081}")
    private String frontendUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Generate a reset token and send email with reset link
     */
    @Transactional
    public void createResetTokenAndSendEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with email: " + email));

        // Delete any existing tokens for this user
        tokenRepository.deleteByUser(user);

        // Create new token
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(30));
        tokenRepository.save(resetToken);

        // Send email
        String resetLink = frontendUrl + "/reset-password?token=" + token;
        sendResetEmail(user.getEmail(), user.getFirstName(), resetLink);
    }

    /**
     * Validate if a reset token is valid and not expired
     */
    public boolean validateToken(String token) {
        return tokenRepository.findByToken(token)
                .map(t -> !t.isExpired())
                .orElse(false);
    }

    /**
     * Reset password using a valid token
     */
    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid reset token"));

        if (resetToken.isExpired()) {
            tokenRepository.delete(resetToken);
            throw new RuntimeException("Reset token has expired. Please request a new one.");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Delete the used token
        tokenRepository.delete(resetToken);
    }

    /**
     * Send a professional HTML reset email
     */
    private void sendResetEmail(String toEmail, String firstName, String resetLink) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Reset Your JobPortal Password");

            String name = (firstName != null && !firstName.isBlank()) ? firstName : "User";

            String htmlContent = "<html><body style=\"font-family: 'Segoe UI', Arial, sans-serif; background-color: #f4f6f8; margin: 0; padding: 0;\">"
                + "<div style=\"max-width: 600px; margin: 40px auto; background: #ffffff; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 20px rgba(0,0,0,0.08);\">"
                + "<div style=\"background: linear-gradient(135deg, #0066FF 0%, #0052CC 100%); padding: 32px; text-align: center;\">"
                + "<h1 style=\"color: #ffffff; margin: 0; font-size: 28px;\">&#128274; JobPortal</h1>"
                + "<p style=\"color: rgba(255,255,255,0.8); margin: 8px 0 0; font-size: 14px;\">Password Reset Request</p>"
                + "</div>"
                + "<div style=\"padding: 40px 32px;\">"
                + "<h2 style=\"color: #1a1a2e; font-size: 22px; margin: 0 0 16px;\">Hi " + name + ",</h2>"
                + "<p style=\"color: #555; line-height: 1.7; margin: 0 0 16px;\">We received a request to reset your password. Click the button below to create a new password:</p>"
                + "<div style=\"text-align: center;\">"
                + "<a href=\"" + resetLink + "\" style=\"display: inline-block; background: #0066FF; color: #ffffff; padding: 14px 40px; border-radius: 8px; text-decoration: none; font-weight: 600; font-size: 16px; margin: 16px 0;\">Reset My Password</a>"
                + "</div>"
                + "<div style=\"background: #FFF8E1; border-left: 4px solid #FFC107; padding: 12px 16px; border-radius: 4px; margin: 20px 0; color: #795548; font-size: 13px;\">"
                + "&#9200; This link will expire in <strong>30 minutes</strong>. If you didn't request this, you can safely ignore this email."
                + "</div>"
                + "<p style=\"font-size: 13px; color: #888;\">If the button doesn't work, copy and paste this link into your browser:<br>"
                + "<a href=\"" + resetLink + "\" style=\"color: #0066FF; word-break: break-all;\">" + resetLink + "</a></p>"
                + "</div>"
                + "<div style=\"padding: 24px 32px; text-align: center; color: #999; font-size: 12px; border-top: 1px solid #eee;\">"
                + "&copy; 2026 JobPortal. All rights reserved.<br>This is an automated email, please do not reply."
                + "</div>"
                + "</div>"
                + "</body></html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send reset email. Please try again later.");
        } catch (Exception e) {
            throw new RuntimeException("Failed to send reset email: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
}
