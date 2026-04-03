package com.example.jobportal.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:8081}")
    private String frontendUrl;

    /**
     * Send email verification link after registration
     */
    public void sendVerificationEmail(String toEmail, String firstName, String token) {
        String verifyLink = frontendUrl + "/verify-email?token=" + token;
        String name = (firstName != null && !firstName.isBlank()) ? firstName : "User";

        String htmlContent = "<html><body style=\"font-family: 'Segoe UI', Arial, sans-serif; background-color: #f4f6f8; margin: 0; padding: 0;\">"
            + "<div style=\"max-width: 600px; margin: 40px auto; background: #ffffff; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 20px rgba(0,0,0,0.08);\">"
            + "<div style=\"background: linear-gradient(135deg, #0066FF 0%, #0052CC 100%); padding: 32px; text-align: center;\">"
            + "<h1 style=\"color: #ffffff; margin: 0; font-size: 28px;\">&#9989; JobPortal</h1>"
            + "<p style=\"color: rgba(255,255,255,0.8); margin: 8px 0 0; font-size: 14px;\">Email Verification</p>"
            + "</div>"
            + "<div style=\"padding: 40px 32px;\">"
            + "<h2 style=\"color: #1a1a2e; font-size: 22px; margin: 0 0 16px;\">Hi " + name + ",</h2>"
            + "<p style=\"color: #555; line-height: 1.7; margin: 0 0 16px;\">Thank you for creating your JobPortal account! Please verify your email address by clicking the button below:</p>"
            + "<div style=\"text-align: center;\">"
            + "<a href=\"" + verifyLink + "\" style=\"display: inline-block; background: #0066FF; color: #ffffff; padding: 14px 40px; border-radius: 8px; text-decoration: none; font-weight: 600; font-size: 16px; margin: 16px 0;\">Verify My Email</a>"
            + "</div>"
            + "<div style=\"background: #E8F5E9; border-left: 4px solid #4CAF50; padding: 12px 16px; border-radius: 4px; margin: 20px 0; color: #2E7D32; font-size: 13px;\">"
            + "Once verified, you'll be able to log in and start exploring job opportunities!"
            + "</div>"
            + "<p style=\"font-size: 13px; color: #888;\">If the button doesn't work, copy and paste this link into your browser:<br>"
            + "<a href=\"" + verifyLink + "\" style=\"color: #0066FF; word-break: break-all;\">" + verifyLink + "</a></p>"
            + "</div>"
            + "<div style=\"padding: 24px 32px; text-align: center; color: #999; font-size: 12px; border-top: 1px solid #eee;\">"
            + "&copy; 2026 JobPortal. All rights reserved.<br>This is an automated email, please do not reply."
            + "</div>"
            + "</div>"
            + "</body></html>";

        sendHtmlEmail(toEmail, "Verify Your JobPortal Account", htmlContent);
    }

    /**
     * Generic HTML email sender
     */
    public void sendHtmlEmail(String toEmail, String subject, String htmlContent) {
        log.info("Attempting to send email to: {} with subject: {}", toEmail, subject);
        log.info("Using SMTP from: {}", fromEmail);
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Email sent successfully to: {}", toEmail);
        } catch (MessagingException e) {
            log.error("MessagingException sending email to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send email. Please try again later.", e);
        } catch (Exception e) {
            log.error("Exception sending email to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }
}
