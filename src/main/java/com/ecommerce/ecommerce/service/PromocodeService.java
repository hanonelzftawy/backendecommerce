package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.PromocodeRequest;
import com.ecommerce.ecommerce.dto.response.PromocodeResponse;
import com.ecommerce.ecommerce.model.Promocode;

import java.math.BigDecimal;

public interface PromocodeService {

    PromocodeResponse createPromocode(PromocodeRequest request);

    PromocodeResponse updatePromocode(Long id, PromocodeRequest request);

    void deletePromocode(Long id);

    Promocode getValidPromocode(String code);

    BigDecimal applyDiscount(Promocode promocode, BigDecimal totalAmount);

    void incrementUsage(Promocode promocode);
}