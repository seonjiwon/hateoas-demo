package dev.hateoas.domain.order.dto;

import dev.hateoas.domain.order.domain.Order.OrderStatus;
import lombok.Builder;

public record OrderResponse() {
    @Builder
    public record OrderCreateResponse(
        Long orderId
    ) {}

    @Builder
    public record OrderDetailResponse(
        Long orderId,
        Long productId,
        int quantity,
        OrderStatus status
    ) {}
}
