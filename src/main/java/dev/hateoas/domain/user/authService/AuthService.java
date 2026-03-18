package dev.hateoas.domain.user.authService;

import dev.hateoas.domain.user.domain.User;
import dev.hateoas.domain.user.dto.AuthRequest;
import dev.hateoas.domain.user.dto.AuthResponse;
import dev.hateoas.domain.user.repository.UserRepository;
import dev.hateoas.global.security.utils.JwtUtils;
import jakarta.transaction.Transactional;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Value("${jwt.expiration}")
    private long expirationMs;

    public void register(AuthRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("이미 존재하는 사용자입니다: " + request.username());
        }

        User user = User.builder()
                        .username(request.username())
                        .password(passwordEncoder.encode(request.password()))
                        .build();

        userRepository.save(user);
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByUsername(request.username())
                                  .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        Instant expiredAt = Instant.now().plusMillis(expirationMs);
        String token = jwtUtils.createToken(user.getId(), expiredAt);

        return AuthResponse.builder()
                           .accessToken(token)
                           .build();
    }
}
