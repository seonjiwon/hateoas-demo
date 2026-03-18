package dev.hateoas.domain.product.dto;

import lombok.Builder;

public record ProductResponse() {

    @Builder
    public record ProductRegisterResponse(
        Long id,
        String name,
        String description,
        int price,
        int stock,
        String category,
        Long userId
    ) {

    }

    @Builder
    public record ProductDetailResponse(
        Long id,
        String name,
        String description,
        int price,
        int stock,
        String category,
        Long userId
    ) {

    }

    @Builder
    public record ProductUpdateResponse(
        Long id,
        String name,
        String description,
        int price,
        int stock,
        String category,
        Long userId
    ) {

    }

    @Builder
    public record ProductDeleteResponse(
        Long id,
        String name,
        String description,
        int price,
        int stock,
        String category,
        Long userId
    ) {

    }
}