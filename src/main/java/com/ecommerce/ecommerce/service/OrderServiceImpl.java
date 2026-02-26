package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.OrderItemRequest;
import com.ecommerce.ecommerce.dto.OrderRequest;
import com.ecommerce.ecommerce.dto.response.OrderResponse;
import com.ecommerce.ecommerce.exception.InsufficientStockException;
import com.ecommerce.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.ecommerce.mapper.OrderMapper;
import com.ecommerce.ecommerce.model.Order;
import com.ecommerce.ecommerce.model.OrderItem;
import com.ecommerce.ecommerce.model.Product;
import com.ecommerce.ecommerce.model.Promocode;
import com.ecommerce.ecommerce.model.User;
import com.ecommerce.ecommerce.model.enums.Role;
import com.ecommerce.ecommerce.repo.OrderRepository;
import com.ecommerce.ecommerce.repo.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PromocodeService promocodeService;
    private final EmailService emailService;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request, User currentUser) {

        Order order = Order.builder()
                .user(currentUser)
                .totalPrice(BigDecimal.ZERO)
                .build();

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {

            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product", itemRequest.getProductId()));

            if (product.getStock() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                        product.getName(), product.getStock(), itemRequest.getQuantity());
            }

            product.setStock(product.getStock() - itemRequest.getQuantity());

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .price(product.getPrice())
                    .build();

            order.addItem(orderItem);

            // Accumulate total
            totalPrice = totalPrice.add(
                    product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
        }

        if (request.getPromoCode() != null && !request.getPromoCode().isBlank()) {

            Promocode promocode = promocodeService.getValidPromocode(request.getPromoCode());

            BigDecimal discountAmount = promocodeService.applyDiscount(promocode, totalPrice);
            totalPrice = totalPrice.subtract(discountAmount);

            // Ensure total never drops below zero
            if (totalPrice.compareTo(BigDecimal.ZERO) < 0) {
                totalPrice = BigDecimal.ZERO;
            }

            order.setDiscountAmount(discountAmount);
            order.setPromoCode(promocode);
            promocodeService.incrementUsage(promocode);
        }

        order.setTotalPrice(totalPrice);

        Order savedOrder = orderRepository.save(order);

        emailService.sendOrderConfirmationEmail(currentUser.getEmail(), savedOrder.getId());

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrders(User currentUser, Pageable pageable) {

        Page<Order> orders;

        if (currentUser.getRole() == Role.ROLE_ADMIN) {
            orders = orderRepository.findAll(pageable);
        } else {
            orders = orderRepository.findByUser(currentUser, pageable);
        }

        return orders.map(orderMapper::toResponse);
    }
}

