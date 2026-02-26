package com.ecommerce.ecommerce.dto.response;

import com.ecommerce.ecommerce.model.enums.DiscountType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PromocodeResponse {
    private Long id;
    private String code;
    private DiscountType discountType;
    private BigDecimal discountValue;
    private LocalDate expiryDate;
    private Integer maxUsage;
    private Integer currentUsage;
}
