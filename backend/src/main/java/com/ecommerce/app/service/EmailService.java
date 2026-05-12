package com.ecommerce.app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Async
    public void sendVerificationEmail(String to, String name, String token) {
        String subject = "Verify Your Email - ShopVerse";
        String link = frontendUrl + "/verify-email?token=" + token;
        String body = "<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto'>"
                + "<h2 style='color:#6366f1'>Welcome to ShopVerse, " + name + "!</h2>"
                + "<p>Please verify your email address by clicking the button below:</p>"
                + "<a href='" + link + "' style='display:inline-block;padding:12px 32px;background:#6366f1;color:white;text-decoration:none;border-radius:8px;margin:16px 0'>Verify Email</a>"
                + "<p style='color:#666;font-size:14px'>This link expires in 24 hours.</p></div>";
        sendHtmlEmail(to, subject, body);
    }

    @Async
    public void sendPasswordResetEmail(String to, String name, String token) {
        String subject = "Reset Your Password - ShopVerse";
        String link = frontendUrl + "/reset-password?token=" + token;
        String body = "<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto'>"
                + "<h2 style='color:#6366f1'>Password Reset Request</h2>"
                + "<p>Hi " + name + ", click the button below to reset your password:</p>"
                + "<a href='" + link + "' style='display:inline-block;padding:12px 32px;background:#6366f1;color:white;text-decoration:none;border-radius:8px;margin:16px 0'>Reset Password</a>"
                + "<p style='color:#666;font-size:14px'>This link expires in 1 hour. If you didn't request this, ignore this email.</p></div>";
        sendHtmlEmail(to, subject, body);
    }

    @Async
    public void sendOrderStatusEmail(String to, String name, String orderNumber, String status) {
        String subject = "Order " + orderNumber + " - " + status + " | ShopVerse";
        String body = "<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto'>"
                + "<h2 style='color:#6366f1'>Order Update</h2>"
                + "<p>Hi " + name + ", your order <strong>#" + orderNumber + "</strong> has been updated to:</p>"
                + "<div style='padding:16px;background:#f0f0ff;border-radius:8px;text-align:center;margin:16px 0'>"
                + "<h3 style='color:#6366f1;margin:0'>" + status + "</h3></div>"
                + "<a href='" + frontendUrl + "/orders' style='display:inline-block;padding:12px 32px;background:#6366f1;color:white;text-decoration:none;border-radius:8px'>View Order</a></div>";
        sendHtmlEmail(to, subject, body);
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            helper.setFrom("noreply@shopverse.com");
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
