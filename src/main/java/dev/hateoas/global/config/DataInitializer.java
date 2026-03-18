package dev.hateoas.global.config;

import dev.hateoas.domain.product.domain.Product;
import dev.hateoas.domain.product.repository.ProductRepository;
import dev.hateoas.domain.user.domain.User;
import dev.hateoas.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        // 기본 사용자
        User admin;
        if (!userRepository.existsByUsername("admin")) {
            admin = userRepository.save(User.builder()
                .username("admin")
                .password(passwordEncoder.encode("1234"))
                .build());
            log.info("기본 사용자 생성 완료: admin / 1234");
        } else {
            admin = userRepository.findByUsername("admin").orElseThrow();
        }

        // 기본 상품 20개
        if (productRepository.count() == 0) {
            Long uid = admin.getId();

            List<Product> products = List.of(
                Product.builder().name("맥북 Pro 16").description("M3 Max 칩 탑재 고성능 노트북").price(3500000).stock(10).category("전자제품").userId(uid).build(),
                Product.builder().name("맥북 Air 15").description("M3 칩 탑재 경량 노트북").price(1900000).stock(15).category("전자제품").userId(uid).build(),
                Product.builder().name("아이패드 Pro").description("M4 칩 탑재 12.9인치 태블릿").price(1700000).stock(20).category("전자제품").userId(uid).build(),
                Product.builder().name("에어팟 프로 2").description("USB-C 노이즈캔슬링 이어폰").price(359000).stock(50).category("전자제품").userId(uid).build(),
                Product.builder().name("삼성 갤럭시 S25").description("스냅드래곤 8 Elite 탑재 플래그십").price(1350000).stock(25).category("전자제품").userId(uid).build(),
                Product.builder().name("LG 그램 17").description("초경량 17인치 노트북").price(2100000).stock(8).category("전자제품").userId(uid).build(),
                Product.builder().name("소니 WH-1000XM5").description("프리미엄 무선 헤드폰").price(450000).stock(30).category("전자제품").userId(uid).build(),
                Product.builder().name("로지텍 MX Master 3S").description("인체공학 무선 마우스").price(129000).stock(40).category("주변기기").userId(uid).build(),
                Product.builder().name("HHKB Professional").description("정전용량 무접점 키보드").price(330000).stock(12).category("주변기기").userId(uid).build(),
                Product.builder().name("IQUNIX MQ80").description("무선 기계식 키보드").price(250000).stock(18).category("주변기기").userId(uid).build(),
                Product.builder().name("Dell U2723QE").description("27인치 4K USB-C 모니터").price(750000).stock(7).category("주변기기").userId(uid).build(),
                Product.builder().name("자바의 정석").description("남궁성 저 Java 기본서").price(35000).stock(100).category("도서").userId(uid).build(),
                Product.builder().name("스프링 부트 핵심 가이드").description("Spring Boot 실무 가이드").price(32000).stock(80).category("도서").userId(uid).build(),
                Product.builder().name("Real MySQL 8.0").description("MySQL 성능 최적화 가이드").price(45000).stock(60).category("도서").userId(uid).build(),
                Product.builder().name("클린 코드").description("로버트 마틴 저 소프트웨어 장인 정신").price(33000).stock(70).category("도서").userId(uid).build(),
                Product.builder().name("나이키 에어맥스 97").description("클래식 러닝화").price(199000).stock(35).category("의류").userId(uid).build(),
                Product.builder().name("뉴발란스 993").description("메이드 인 USA 프리미엄 러닝화").price(259000).stock(20).category("의류").userId(uid).build(),
                Product.builder().name("스타벅스 텀블러").description("스테인리스 473ml 보온 텀블러").price(35000).stock(90).category("생활용품").userId(uid).build(),
                Product.builder().name("무지 볼펜 세트").description("0.5mm 젤 잉크 10개입").price(12000).stock(150).category("생활용품").userId(uid).build(),
                Product.builder().name("삼성 T7 SSD 1TB").description("USB 3.2 외장 SSD").price(139000).stock(22).category("전자제품").userId(uid).build()
            );

            productRepository.saveAll(products);
            log.info("기본 상품 {}개 생성 완료", products.size());
        }
    }
}
