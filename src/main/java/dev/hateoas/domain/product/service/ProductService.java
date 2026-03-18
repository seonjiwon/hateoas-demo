package dev.hateoas.domain.product.service;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import dev.hateoas.domain.order.controller.OrderController;
import dev.hateoas.domain.product.controller.ProductController;
import dev.hateoas.domain.product.domain.Product;
import dev.hateoas.domain.product.dto.ProductRequest.RegisterRequest;
import dev.hateoas.domain.product.dto.ProductRequest.ChangeRequest;
import dev.hateoas.domain.product.dto.ProductResponse.ProductDeleteResponse;
import dev.hateoas.domain.product.dto.ProductResponse.ProductDetailResponse;
import dev.hateoas.domain.product.dto.ProductResponse.ProductRegisterResponse;
import dev.hateoas.domain.product.dto.ProductResponse.ProductUpdateResponse;
import dev.hateoas.domain.product.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    // ========== 등록 ==========
    public EntityModel<ProductRegisterResponse> registerProduct(RegisterRequest request, Long userId) {
        Product savedProduct = productRepository.save(Product.builder()
                                                             .name(request.name())
                                                             .description(request.description())
                                                             .price(request.price())
                                                             .stock(request.stock())
                                                             .category(request.category())
                                                             .userId(userId)
                                                             .build());

        ProductRegisterResponse dto = ProductRegisterResponse.builder()
                                                             .id(savedProduct.getId())
                                                             .name(savedProduct.getName())
                                                             .description(savedProduct.getDescription())
                                                             .price(savedProduct.getPrice())
                                                             .stock(savedProduct.getStock())
                                                             .category(savedProduct.getCategory())
                                                             .userId(savedProduct.getUserId())
                                                             .build();

        return EntityModel.of(dto,
            linkTo(methodOn(ProductController.class).getProduct(savedProduct.getId())).withSelfRel(),
            Link.of("/swagger-ui/index.html").withRel("profile"),
            linkTo(methodOn(ProductController.class).getProducts(0, 10, null))
                .withRel("list-products").withType("GET"),
            linkTo(methodOn(ProductController.class).updateProduct(savedProduct.getId(), null))
                .withRel("update-product").withType("PUT"),
            linkTo(methodOn(ProductController.class).deleteProduct(savedProduct.getId()))
                .withRel("delete-product").withType("DELETE")
        );
    }

    public PagedModel<EntityModel<ProductDetailResponse>> getProducts(int page, int size, String category) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Product> productPage = (category != null && !category.isBlank())
            ? productRepository.findByCategory(category, pageable)
            : productRepository.findAll(pageable);

        List<EntityModel<ProductDetailResponse>> products = productPage.getContent().stream()
                                                                       .map(product -> EntityModel.of(
                                                                           toDetailDto(product),
                                                                           linkTo(methodOn(ProductController.class).getProduct(product.getId())).withSelfRel()
                                                                       ))
                                                                       .toList();

        PagedModel.PageMetadata metadata = new PagedModel.PageMetadata(
            productPage.getSize(), productPage.getNumber(),
            productPage.getTotalElements(), productPage.getTotalPages()
        );

        return PagedModel.of(products, metadata,
            linkTo(methodOn(ProductController.class).getProducts(page, size, category)).withSelfRel()
        );
    }

    public EntityModel<ProductDetailResponse> getProduct(Long id) {
        Product product = productRepository.findById(id)
                                           .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 상품입니다. id=" + id));

        List<Link> links = new ArrayList<>();

        // 기본 링크: self, profile
        links.add(linkTo(methodOn(ProductController.class).getProduct(product.getId())).withSelfRel());
        links.add(Link.of("/swagger-ui/index.html").withRel("profile"));

        // 인증된 사용자인지 확인
        Long currentUserId = getCurrentUserIdOrNull();

        if (currentUserId != null) {
            // 재고가 있으면 order 링크
            if (product.getStock() > 0) {
                links.add(Link.of("/api/orders").withRel("order").withType("POST"));
            }

            // 본인 상품이면 update, delete 링크
            if (product.getUserId().equals(currentUserId)) {
                links.add(linkTo(methodOn(ProductController.class).updateProduct(product.getId(), null))
                    .withRel("update-product").withType("PUT"));
                links.add(linkTo(methodOn(ProductController.class).deleteProduct(product.getId()))
                    .withRel("delete-product").withType("DELETE"));
            }
        }

        return EntityModel.of(toDetailDto(product), links);
    }

    public EntityModel<ProductUpdateResponse> updateProduct(Long id, ChangeRequest request, Long userId) {
        Product product = productRepository.findById(id)
                                           .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 상품입니다. id=" + id));

        if (!product.getUserId().equals(userId)) {
            throw new SecurityException("본인의 상품만 수정할 수 있습니다.");
        }

        product.update(request.name(), request.description(), request.price(), request.stock(), request.category());

        ProductUpdateResponse dto = ProductUpdateResponse.builder()
                                                         .id(product.getId()).name(product.getName()).description(product.getDescription())
                                                         .price(product.getPrice()).stock(product.getStock())
                                                         .category(product.getCategory()).userId(product.getUserId())
                                                         .build();

        return EntityModel.of(dto,
            linkTo(methodOn(ProductController.class).getProduct(product.getId()))
                .withSelfRel().withType("GET"),
            Link.of("/swagger-ui/index.html").withRel("profile"),
            linkTo(methodOn(ProductController.class).getProducts(0, 10, null))
                .withRel("list-products").withType("GET"),
            linkTo(methodOn(ProductController.class).deleteProduct(product.getId()))
                .withRel("delete-product").withType("DELETE")
        );
    }

    public EntityModel<ProductDeleteResponse> deleteProduct(Long id, Long userId) {
        Product product = productRepository.findById(id)
                                           .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 상품입니다. id=" + id));

        if (!product.getUserId().equals(userId)) {
            throw new SecurityException("본인의 상품만 삭제할 수 있습니다.");
        }

        ProductDeleteResponse dto = ProductDeleteResponse.builder()
                                                         .id(product.getId()).name(product.getName()).description(product.getDescription())
                                                         .price(product.getPrice()).stock(product.getStock())
                                                         .category(product.getCategory()).userId(product.getUserId())
                                                         .build();

        productRepository.delete(product);

        return EntityModel.of(dto,
            linkTo(methodOn(ProductController.class).getProduct(product.getId())).withSelfRel(),
            Link.of("/swagger-ui/index.html").withRel("profile"),
            linkTo(methodOn(ProductController.class).getProducts(0, 10, null))
                .withRel("list-products").withType("GET")
        );
    }

    private Long getCurrentUserIdOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null || !(auth.getPrincipal() instanceof Long)) {
            return null;
        }
        return (Long) auth.getPrincipal();
    }

    private ProductDetailResponse toDetailDto(Product product) {
        return ProductDetailResponse.builder()
                                    .id(product.getId()).name(product.getName()).description(product.getDescription())
                                    .price(product.getPrice()).stock(product.getStock())
                                    .category(product.getCategory()).userId(product.getUserId())
                                    .build();
    }
}