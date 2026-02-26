package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.PromocodeRequest;
import com.ecommerce.ecommerce.dto.response.PromocodeResponse;
import com.ecommerce.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.ecommerce.exception.InvalidPromocodeException;
import com.ecommerce.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.ecommerce.mapper.PromocodeMapper;
import com.ecommerce.ecommerce.model.Promocode;
import com.ecommerce.ecommerce.model.enums.DiscountType;
import com.ecommerce.ecommerce.repo.PromocodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PromocodeServiceImpl implements PromocodeService {

    private final PromocodeRepository promocodeRepository;
    private final PromocodeMapper promocodeMapper;

    @Override
    public PromocodeResponse createPromocode(PromocodeRequest request) {
        if (promocodeRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Promocode", "code", request.getCode());
        }

        Promocode promocode = promocodeMapper.toEntity(request);
        promocode.setCurrentUsage(0);

        Promocode saved = promocodeRepository.save(promocode);
        return promocodeMapper.toResponse(saved);
    }

    @Override
    public PromocodeResponse updatePromocode(Long id, PromocodeRequest request) {
        Promocode promocode = promocodeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promocode", id));

        if (promocodeRepository.existsByCodeAndIdNot(request.getCode(), id)) {
            throw new DuplicateResourceException("Promocode", "code", request.getCode());
        }

        promocode.setCode(request.getCode());
        promocode.setDiscountType(request.getDiscountType());
        promocode.setDiscountValue(request.getDiscountValue());
        promocode.setExpiryDate(request.getExpiryDate());
        promocode.setMaxUsage(request.getMaxUsage());

        Promocode updated = promocodeRepository.save(promocode);
        return promocodeMapper.toResponse(updated);
    }

    @Override
    public void deletePromocode(Long id) {
        Promocode promocode = promocodeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promocode", id));
        promocodeRepository.delete(promocode);
    }

    @Override
    public Promocode getValidPromocode(String code) {
        Promocode promocode = promocodeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Promocode", "code", code));

        if (promocode.getExpiryDate().isBefore(LocalDate.now())) {
            throw new InvalidPromocodeException("Promocode has expired");
        }

        if (promocode.getCurrentUsage() >= promocode.getMaxUsage()) {
            throw new InvalidPromocodeException("Promocode usage limit reached");
        }

        return promocode;
    }

    @Override
    public BigDecimal applyDiscount(Promocode promocode, BigDecimal totalAmount) {
        BigDecimal discount;

        if (promocode.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = totalAmount.multiply(promocode.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            discount = promocode.getDiscountValue();
        }

        // Discount cannot exceed the total amount
        return discount.min(totalAmount);
    }

    @Override
    public void incrementUsage(Promocode promocode) {
        promocode.setCurrentUsage(promocode.getCurrentUsage() + 1);
        promocodeRepository.save(promocode);
    }
}

