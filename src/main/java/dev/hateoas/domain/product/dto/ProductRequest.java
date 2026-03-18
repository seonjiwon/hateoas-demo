package dev.hateoas.domain.product.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

public record ProductRequest() {

    public record RegisterRequest(
        @NotBlank String name,
        @Length(max = 1000) String description,
        @Min(value = 0) int price,
        @Min(value = 1) int stock,
        @NotBlank String category
    ) {}

    public record ChangeRequest(
        @NotBlank String name,
        @Length(max = 1000) String description,
        @Min(value = 0) int price,
        @Min(value = 1) int stock,
        @NotBlank String category
    ) {}
}