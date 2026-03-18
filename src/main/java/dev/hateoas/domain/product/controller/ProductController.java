package dev.hateoas.domain.product.controller;

import dev.hateoas.domain.product.dto.ProductRequest.RegisterRequest;
import dev.hateoas.domain.product.dto.ProductRequest.ChangeRequest;
import dev.hateoas.domain.product.dto.ProductResponse.ProductDeleteResponse;
import dev.hateoas.domain.product.dto.ProductResponse.ProductDetailResponse;
import dev.hateoas.domain.product.dto.ProductResponse.ProductRegisterResponse;
import dev.hateoas.domain.product.dto.ProductResponse.ProductUpdateResponse;
import dev.hateoas.domain.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@Tag(name = "상품 API", description = "상품을 등록, 수정, 삭제, 조회합니다.")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "상품 등록", description = "인증된 사용자가 상품을 등록합니다.")
    public ResponseEntity<EntityModel<ProductRegisterResponse>> registerProduct(
        @Valid @RequestBody RegisterRequest request,
        Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();
        EntityModel<ProductRegisterResponse> response =
            productService.registerProduct(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "상품 목록 조회")
    public ResponseEntity<PagedModel<EntityModel<ProductDetailResponse>>> getProducts(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String category
    ) {
        PagedModel<EntityModel<ProductDetailResponse>> response =
            productService.getProducts(page, size, category);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "상품 상세 조회")
    public ResponseEntity<EntityModel<ProductDetailResponse>> getProduct(@PathVariable Long id) {
        EntityModel<ProductDetailResponse> response = productService.getProduct(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "상품 수정")
    public ResponseEntity<EntityModel<ProductUpdateResponse>> updateProduct(
        @PathVariable Long id,
        @Valid @RequestBody ChangeRequest request
    ) {
        Long userId = getUserIdFromContext();
        EntityModel<ProductUpdateResponse> response =
            productService.updateProduct(id, request, userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "상품 삭제")
    public ResponseEntity<EntityModel<ProductDeleteResponse>> deleteProduct(@PathVariable Long id) {
        Long userId = getUserIdFromContext();
        EntityModel<ProductDeleteResponse> response =
            productService.deleteProduct(id, userId);
        return ResponseEntity.ok(response);
    }

    private Long getUserIdFromContext() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}