package com.ecommerce.ecommerce.controller;

import com.ecommerce.ecommerce.dto.PromocodeRequest;
import com.ecommerce.ecommerce.dto.response.PromocodeResponse;
import com.ecommerce.ecommerce.service.PromocodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promocodes")
@RequiredArgsConstructor
public class PromocodeController {

    private final PromocodeService promocodeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PromocodeResponse> createPromocode(
            @Valid @RequestBody PromocodeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(promocodeService.createPromocode(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PromocodeResponse> updatePromocode(
            @PathVariable Long id,
            @Valid @RequestBody PromocodeRequest request) {
        return ResponseEntity.ok(promocodeService.updatePromocode(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePromocode(@PathVariable Long id) {
        promocodeService.deletePromocode(id);
        return ResponseEntity.noContent().build();
    }
}