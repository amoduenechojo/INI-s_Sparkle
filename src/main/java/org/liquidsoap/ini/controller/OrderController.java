package org.liquidsoap.ini.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.dto.request.CheckoutRequest;
import org.liquidsoap.ini.dto.response.OrderResponse;
import org.liquidsoap.ini.model.User;
import org.liquidsoap.ini.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
            @AuthenticationPrincipal User customer,
            @Valid @RequestBody CheckoutRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(customer, request));
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> myOrders(
            @AuthenticationPrincipal User customer, Pageable pageable
    ) {
        return ResponseEntity.ok(orderService.myOrders(customer, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> myOrderById(
            @AuthenticationPrincipal User customer, @PathVariable UUID id
    ) {
        return ResponseEntity.ok(orderService.myOrderById(customer, id));
    }
}
