package com.ecommerce.ecommerce.service;

public interface EmailService {
    void sendOrderConfirmationEmail(String to, Long orderId);
}
