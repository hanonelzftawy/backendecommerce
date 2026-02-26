package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.OrderRequest;
import com.ecommerce.ecommerce.dto.response.OrderResponse;
import com.ecommerce.ecommerce.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    OrderResponse createOrder(OrderRequest request, User currentUser);

    Page<OrderResponse> getOrders(User currentUser, Pageable pageable);
}