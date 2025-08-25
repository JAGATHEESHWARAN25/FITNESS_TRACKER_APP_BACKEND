package com.examly.springapp.service;

import com.examly.springapp.model.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

    @Value("${app.mail.from}")
    private String senderEmailAddress;

    @Value("${spring.application.name:Fitness Tracker}")
    private String senderName; // fallback if not provided

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordReset(User user, String token)
            throws MessagingException, UnsupportedEncodingException {
        String link = frontendBaseUrl + "/reset-password?token=" + token;

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(senderEmailAddress, senderName);
        helper.setTo(user.getEmail());
        helper.setSubject("Reset Your Password - Fitness Tracker");

        String htmlContent =
                "<html><body>" +
                        "<p>Hi <strong>" + user.getUsername() + "</strong>,</p>" +
                        "<p>You requested to reset your password. Click the link below to reset it:</p>" +
                        "<p><a href=\"" + link + "\">Reset Password</a></p>" +
                        "<p>This link will expire in 30 minutes. If you didn’t request this, you can safely ignore this email.</p>" +
                        "<br/>" +
                        "<p>Thanks,<br/>Fitness Tracker Team</p>" +
                        "</body></html>";

        helper.setText(htmlContent, true);

        mailSender.send(message);
    }
}
