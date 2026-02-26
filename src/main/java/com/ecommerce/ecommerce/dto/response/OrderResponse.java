package com.ecommerce.ecommerce.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {
    private Long id;
    private BigDecimal totalPrice;
    private BigDecimal discountAmount;
    private String status;
    private LocalDateTime createdAt;
    private String promoCode;
    private List<OrderItemResponse> items;
}