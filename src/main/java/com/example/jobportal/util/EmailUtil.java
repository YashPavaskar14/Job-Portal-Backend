package com.example.jobportal.util;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.internet.MimeMessage;

@Component
@RequiredArgsConstructor
public class EmailUtil {

    private final JavaMailSender mailSender;

    // ── Job Alert Email ──────────────────────────────
    public void sendJobAlert(String toEmail, String jobTitle) {
        String subject = "🔔 New Job Alert: " + jobTitle;
        String html = buildEmailTemplate(
                "New Job Match!",
                "A new job matching your profile has been posted.",
                "<p style='font-size:18px;font-weight:bold;color:#1a56db;margin:16px 0 8px;'>" + jobTitle + "</p>"
                        + "<p style='color:#6b7280;'>This position matches your skills and preferences. Check it out now!</p>",
                "View Job",
                "http://localhost:8081/jobs"
        );
        sendHtmlEmail(toEmail, subject, html);
    }

    // ── Application Status Update ────────────────────
    public void sendApplicationStatusUpdate(String toEmail, String userName, String jobTitle, String companyName, String status) {
        String statusEmoji = getStatusEmoji(status);
        String subject = statusEmoji + " Application Update: " + jobTitle;
        String statusMessage = getStatusMessage(status);

        String html = buildEmailTemplate(
                "Application Status Update",
                "Hi " + (userName != null ? userName : "there") + ", your application status has changed.",
                "<div style='background:#f8fafc;border-radius:8px;padding:16px;margin:16px 0;'>"
                        + "<p style='margin:0 0 4px;color:#6b7280;font-size:13px;'>POSITION</p>"
                        + "<p style='margin:0 0 12px;font-weight:bold;font-size:16px;'>" + jobTitle + "</p>"
                        + "<p style='margin:0 0 4px;color:#6b7280;font-size:13px;'>COMPANY</p>"
                        + "<p style='margin:0 0 12px;font-weight:bold;font-size:16px;'>" + (companyName != null ? companyName : "—") + "</p>"
                        + "<p style='margin:0 0 4px;color:#6b7280;font-size:13px;'>NEW STATUS</p>"
                        + "<p style='margin:0;font-weight:bold;font-size:16px;color:" + getStatusColor(status) + ";'>" + statusEmoji + " " + status + "</p>"
                        + "</div>"
                        + "<p style='color:#6b7280;'>" + statusMessage + "</p>",
                "View My Applications",
                "http://localhost:8081/applications"
        );
        sendHtmlEmail(toEmail, subject, html);
    }

    // ── Offer Notification ───────────────────────────
    public void sendOfferNotification(String toEmail, String userName, String jobTitle, String companyName, Double salary, String message) {
        String subject = "🎉 You received a job offer: " + jobTitle;
        String salaryHtml = salary != null
                ? "<div style='background:#ecfdf5;border:2px solid #a7f3d0;border-radius:8px;padding:16px;margin:12px 0;text-align:center;'>"
                + "<p style='margin:0;color:#059669;font-size:13px;font-weight:600;'>OFFERED SALARY</p>"
                + "<p style='margin:4px 0 0;font-size:24px;font-weight:bold;color:#047857;'>₹" + String.format("%.1f", salary / 100000) + " LPA</p>"
                + "</div>"
                : "";
        String messageHtml = message != null && !message.isEmpty()
                ? "<div style='background:#eff6ff;border-left:4px solid #3b82f6;padding:12px 16px;margin:12px 0;border-radius:0 8px 8px 0;'>"
                + "<p style='margin:0 0 4px;color:#6b7280;font-size:12px;'>MESSAGE FROM EMPLOYER</p>"
                + "<p style='margin:0;color:#1e40af;'>" + message + "</p></div>"
                : "";

        String html = buildEmailTemplate(
                "🎉 Congratulations!",
                "Hi " + (userName != null ? userName : "there") + ", you've received a job offer!",
                "<p style='font-size:18px;font-weight:bold;margin:12px 0 4px;'>" + jobTitle + "</p>"
                        + "<p style='color:#6b7280;margin:0 0 12px;'>" + (companyName != null ? companyName : "") + "</p>"
                        + salaryHtml + messageHtml,
                "Review Offer",
                "http://localhost:8081/applications"
        );
        sendHtmlEmail(toEmail, subject, html);
    }

    // ── Interview Notification ───────────────────────
    public void sendInterviewNotification(String toEmail, String userName, String jobTitle, String companyName) {
        String subject = "📅 Interview Scheduled: " + jobTitle;
        String html = buildEmailTemplate(
                "Interview Scheduled!",
                "Hi " + (userName != null ? userName : "there") + ", great news! You've been selected for an interview.",
                "<div style='background:#f5f3ff;border:2px solid #c4b5fd;border-radius:8px;padding:16px;margin:16px 0;'>"
                        + "<p style='margin:0 0 4px;color:#7c3aed;font-size:13px;font-weight:600;'>INTERVIEW FOR</p>"
                        + "<p style='margin:0;font-size:18px;font-weight:bold;'>" + jobTitle + "</p>"
                        + "<p style='margin:4px 0 0;color:#6b7280;'>" + (companyName != null ? companyName : "") + "</p>"
                        + "</div>"
                        + "<p style='color:#6b7280;'>The employer will contact you with further details. Make sure your profile is up to date!</p>",
                "View Application",
                "http://localhost:8081/applications"
        );
        sendHtmlEmail(toEmail, subject, html);
    }

    // ── Test Email ───────────────────────────────────
    public void sendTestEmail(String toEmail, String userName) {
        String subject = "✅ JobPortal Email Alerts Working!";
        String html = buildEmailTemplate(
                "Email Alerts Connected!",
                "Hi " + (userName != null ? userName : "there") + ", your email alerts are set up successfully.",
                "<div style='background:#ecfdf5;border-radius:8px;padding:16px;margin:16px 0;text-align:center;'>"
                        + "<p style='font-size:40px;margin:0;'>✅</p>"
                        + "<p style='font-size:16px;font-weight:bold;color:#059669;margin:8px 0 4px;'>All Set!</p>"
                        + "<p style='color:#6b7280;margin:0;'>You'll now receive email notifications for job alerts, application updates, and more.</p>"
                        + "</div>",
                "Go to Dashboard",
                "http://localhost:8081/dashboard"
        );
        sendHtmlEmail(toEmail, subject, html);
    }

    // ══════════════════════════════════════════════════
    // ── HTML Template Builder ────────────────────────
    // ══════════════════════════════════════════════════

    private String buildEmailTemplate(String heading, String subheading, String bodyContent, String buttonText, String buttonUrl) {
        return "<!DOCTYPE html>"
                + "<html><head><meta charset='UTF-8'></head>"
                + "<body style='margin:0;padding:0;font-family:-apple-system,BlinkMacSystemFont,Segoe UI,Roboto,sans-serif;background:#f3f4f6;'>"
                + "<div style='max-width:560px;margin:0 auto;padding:24px;'>"
                // Header
                + "<div style='background:linear-gradient(135deg,#1e40af,#3b82f6);border-radius:12px 12px 0 0;padding:24px 32px;text-align:center;'>"
                + "<h1 style='margin:0;color:#fff;font-size:22px;'>JobPortal</h1>"
                + "</div>"
                // Body
                + "<div style='background:#fff;padding:32px;border-radius:0 0 12px 12px;box-shadow:0 2px 8px rgba(0,0,0,0.06);'>"
                + "<h2 style='margin:0 0 8px;font-size:20px;color:#111827;'>" + heading + "</h2>"
                + "<p style='color:#6b7280;margin:0 0 20px;font-size:14px;'>" + subheading + "</p>"
                + "<hr style='border:none;border-top:1px solid #e5e7eb;margin:16px 0;'/>"
                + bodyContent
                + "<div style='text-align:center;margin:24px 0 8px;'>"
                + "<a href='" + buttonUrl + "' style='display:inline-block;background:#1e40af;color:#fff;padding:12px 32px;border-radius:8px;text-decoration:none;font-weight:600;font-size:14px;'>"
                + buttonText + "</a>"
                + "</div>"
                + "</div>"
                // Footer
                + "<div style='text-align:center;padding:16px;'>"
                + "<p style='color:#9ca3af;font-size:12px;margin:0;'>You're receiving this because you have email alerts enabled on JobPortal.</p>"
                + "<p style='color:#9ca3af;font-size:12px;margin:4px 0 0;'>Manage your preferences from your dashboard.</p>"
                + "</div>"
                + "</div></body></html>";
    }

    private void sendHtmlEmail(String toEmail, String subject, String htmlContent) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            helper.setFrom("yashpavaskar123@gmail.com", "JobPortal");
            mailSender.send(msg);
            System.out.println("✅ Email sent to " + toEmail + " | Subject: " + subject);
        } catch (Exception e) {
            System.out.println("❌ Failed to send email to " + toEmail + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ── Helpers ──────────────────────────────────────

    private String getStatusEmoji(String status) {
        switch (status != null ? status : "") {
            case "REVIEWED": return "👀";
            case "INTERVIEW": return "📅";
            case "OFFERED": return "🎉";
            case "ACCEPTED": return "✅";
            case "DECLINED": return "❌";
            case "REJECTED": return "😞";
            default: return "📋";
        }
    }

    private String getStatusColor(String status) {
        switch (status != null ? status : "") {
            case "REVIEWED": return "#d97706";
            case "INTERVIEW": return "#7c3aed";
            case "OFFERED": return "#059669";
            case "ACCEPTED": return "#16a34a";
            case "REJECTED": return "#dc2626";
            default: return "#374151";
        }
    }

    private String getStatusMessage(String status) {
        switch (status != null ? status : "") {
            case "REVIEWED": return "Your application has been reviewed by the hiring team. Stay tuned for updates!";
            case "INTERVIEW": return "Congratulations! You've been shortlisted for an interview. Prepare well!";
            case "OFFERED": return "Amazing! You've received a job offer. Check your applications to review it.";
            case "ACCEPTED": return "Congratulations! Your offer has been confirmed.";
            case "REJECTED": return "Unfortunately, the employer has decided to move forward with other candidates.";
            default: return "Your application status has been updated.";
        }
    }
}
