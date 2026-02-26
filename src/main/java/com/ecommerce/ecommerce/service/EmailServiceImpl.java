package com.ecommerce.ecommerce.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;

    @Override
    @Async
    public void sendOrderConfirmationEmail(String to, Long orderId) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Order Created");
            message.setText("Your order #" + orderId + " has been created successfully.");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send order confirmation email to {} for order #{}: {}",
                    to, orderId, e.getMessage());
        }
    }
}