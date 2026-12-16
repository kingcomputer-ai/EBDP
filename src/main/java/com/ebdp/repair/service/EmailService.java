package com.ebdp.repair.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends transactional emails (account verification and password recovery).
 * Uses SMTP when MAIL_HOST is configured; logs safely when running locally without SMTP.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.username:noreply@ebdp.et}")
    private String fromAddress;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSender = mailSenderProvider.getIfAvailable();
    }

    public boolean isSmtpConfigured() {
        return mailSender != null && mailHost != null && !mailHost.isBlank();
    }

    public void sendEmail(String to, String subject, String body) {
        if (!isSmtpConfigured()) {
            // Never log email bodies: password-reset and verification links contain live tokens.
            log.warn("SMTP is not configured; transactional email was not sent.");
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress.isBlank() ? "noreply@ebdp.et" : fromAddress);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
