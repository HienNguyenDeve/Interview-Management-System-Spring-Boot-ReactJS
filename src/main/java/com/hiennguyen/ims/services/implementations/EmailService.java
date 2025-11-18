package com.hiennguyen.ims.services.implementations;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.hiennguyen.ims.dtos.email.EmailRequestDTO;
import com.hiennguyen.ims.services.interfaces.IEmailService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@Transactional
public class EmailService implements IEmailService{
    
    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String from;

    @Override
    @Async
    public void sendEmailAsync(EmailRequestDTO request) {
        if (request.getTo() == null || request.getTo().isEmpty()) {
            throw new RuntimeException("Email recipient is required");
        }

        if (request.getSubject() == null || request.getSubject().isEmpty()) {
            throw new RuntimeException("Email subject is required");
        }

        MimeMessage message = mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(from);
            helper.setTo(request.getTo());
            helper.setSubject(request.getSubject());
            helper.setText(generateEmailBody(request.getTemplateName(), request), true);

            if (request.getCc() != null && !request.getCc().isEmpty()) {
                helper.setCc(request.getCc());
            }

            if (request.getBcc() != null && !request.getBcc().isBlank()) {
                helper.setBcc(request.getBcc());
            }
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    private String generateEmailBody(String templateName, EmailRequestDTO request) {
        Context context = new Context();
        context.setVariables(request.getVariables());
        String body = templateEngine.process(templateName, context);
        return body;
    }
    
}
