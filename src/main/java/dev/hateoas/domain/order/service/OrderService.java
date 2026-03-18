package dev.hateoas.domain.order.service;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import dev.hateoas.domain.order.controller.OrderController;
import dev.hateoas.domain.order.domain.Order;
import dev.hateoas.domain.order.dto.OrderRequest;
import dev.hateoas.domain.order.dto.OrderResponse.OrderCreateResponse;
import dev.hateoas.domain.order.dto.OrderResponse.OrderDetailResponse;
import dev.hateoas.domain.order.repository.OrderRepository;
import dev.hateoas.domain.product.controller.ProductController;
import dev.hateoas.domain.product.domain.Product;
import dev.hateoas.domain.product.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public EntityModel<OrderCreateResponse> createOrder(OrderRequest request, Long userId) {
        Product product = productRepository.findById(request.productId())
                                           .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 상품입니다. id=" + request.productId()));

        product.decreaseStock(request.quantity());

        Order order = orderRepository.save(Order.builder()
                                                .productId(request.productId())
                                                .userId(userId)
                                                .quantity(request.quantity())
                                                .build());

        OrderCreateResponse response = OrderCreateResponse.builder()
                                                     .orderId(order.getId())
                                                     .build();

        return EntityModel.of(response,
            linkTo(methodOn(OrderController.class).getOrder(order.getId())).withSelfRel(),
            Link.of("/swagger-ui/index.html").withRel("profile"),
            linkTo(methodOn(ProductController.class).getProduct(request.productId())).withRel("product"),
            linkTo(methodOn(ProductController.class).getProducts(0, 10, null)).withRel("list-products")
        );
    }

    public EntityModel<OrderDetailResponse> getOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                                     .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 주문입니다. id=" + orderId));

        if (!order.getUserId().equals(userId)) {
            throw new SecurityException("본인의 주문만 조회할 수 있습니다.");
        }

        OrderDetailResponse response = OrderDetailResponse.builder()
                                                     .orderId(order.getId())
                                                     .productId(order.getProductId())
                                                     .quantity(order.getQuantity())
                                                     .status(order.getStatus())
                                                     .build();

        return EntityModel.of(response,
            linkTo(methodOn(OrderController.class).getOrder(order.getId())).withSelfRel(),
            Link.of("/swagger-ui/index.html").withRel("profile"),
            linkTo(methodOn(ProductController.class).getProduct(order.getProductId())).withRel("product"),
            linkTo(methodOn(ProductController.class).getProducts(0, 10, null)).withRel("list-products")
        );
    }
}