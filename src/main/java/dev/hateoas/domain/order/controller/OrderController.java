package dev.hateoas.domain.order.controller;

import dev.hateoas.domain.order.dto.OrderRequest;
import dev.hateoas.domain.order.dto.OrderResponse.OrderCreateResponse;
import dev.hateoas.domain.order.dto.OrderResponse.OrderDetailResponse;
import dev.hateoas.domain.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "주문 API", description = "상품 주문 및 주문 내역 조회")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "상품 주문")
    public ResponseEntity<EntityModel<OrderCreateResponse>> createOrder(
        @Valid @RequestBody OrderRequest request
    ) {
        Long userId = getUserIdFromContext();
        EntityModel<OrderCreateResponse> response = orderService.createOrder(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "주문 내역 조회")
    public ResponseEntity<EntityModel<OrderDetailResponse>> getOrder(
        @PathVariable Long orderId
    ) {
        Long userId = getUserIdFromContext();
        EntityModel<OrderDetailResponse> response = orderService.getOrder(orderId, userId);
        return ResponseEntity.ok(response);
    }

    private Long getUserIdFromContext() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}