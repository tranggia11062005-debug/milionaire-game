package com.trieuphu.millionaire_game_backend.config;

import com.trieuphu.millionaire_game_backend.entity.Role;
import com.trieuphu.millionaire_game_backend.repository.AuthTokenRepository;
import com.trieuphu.millionaire_game_backend.repository.RoleRepository;
import com.trieuphu.millionaire_game_backend.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        var resolver = new DefaultBearerTokenResolver();
        var challenge = new BearerTokenAuthenticationEntryPoint();
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sessions -> sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .bearerTokenResolver(request -> isPublicAuthRequest(request.getMethod(), request.getServletPath())
                                ? null : resolver.resolve(request))
                        .jwt(jwt -> {})
                        .authenticationEntryPoint((request, response, exception) -> {
                            challenge.commence(request, response, exception);
                            writeUnauthorized(response);
                        }))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecretKey authSigningKey(@Value("${app.auth.jwt-secret:${AUTH_JWT_SECRET:}}") String configured) {
        byte[] key = new byte[32];
        if (configured.isBlank()) {
            new SecureRandom().nextBytes(key);
        } else {
            key = Base64.getDecoder().decode(configured.strip());
            if (key.length < 32) {
                throw new IllegalArgumentException("AUTH_JWT_SECRET requires at least 32 Base64-encoded bytes.");
            }
        }
        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        return NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey key, AuthTokenRepository tokens) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(AuthService.TOKEN_ISSUER),
                jwt -> validateSession(jwt, tokens)));
        return decoder;
    }

    @Bean
    ApplicationRunner createPlayerRole(RoleRepository roles) {
        return args -> {
            if (roles.findByRoleNameIgnoreCase("PLAYER").isEmpty()) {
                Role role = new Role();
                role.roleName = "PLAYER";
                roles.save(role);
            }
        };
    }

    private static boolean isPublicAuthRequest(String method, String path) {
        return "POST".equals(method) && ("/api/auth/register".equals(path) || "/api/auth/login".equals(path));
    }

    private static OAuth2TokenValidatorResult validateSession(Jwt jwt, AuthTokenRepository tokens) {
        String subject = jwt.getSubject();
        if (jwt.getId() != null && subject != null && subject.matches("[1-9][0-9]{0,18}")) {
            Long id;
            try {
                id = Long.valueOf(subject);
            } catch (NumberFormatException exception) {
                return invalidSession();
            }
            if (tokens.existsByTokenIdAndUser_UserIdAndUser_StatusTrueAndExpiresAtAfter(
                    jwt.getId(), id, Instant.now())) {
                return OAuth2TokenValidatorResult.success();
            }
        }
        return invalidSession();
    }

    private static OAuth2TokenValidatorResult invalidSession() {
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
    }

    private static void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"message\":\"Phiên đăng nhập không hợp lệ hoặc đã hết hạn.\"}");
    }
}
