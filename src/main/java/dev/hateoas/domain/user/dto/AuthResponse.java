package dev.hateoas.domain.user.dto;

import lombok.Builder;

@Builder
public record AuthResponse(
    String accessToken
) {
}
