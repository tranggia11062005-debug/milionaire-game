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
import java.util.List;
import java.util.Locale;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {
    private static final RequestMatcher PUBLIC_REQUESTS = new OrRequestMatcher(
            PathPatternRequestMatcher.pathPattern(HttpMethod.GET, "/api/health"),
            PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/api/auth/register"),
            PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/api/auth/login"),
            PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/api/auth/forgot-password"),
            PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/api/auth/reset-password"));

    @Bean
    SecurityFilterChain security(HttpSecurity http, AuthTokenRepository tokens) throws Exception {
        var resolver = new DefaultBearerTokenResolver();
        var challenge = new BearerTokenAuthenticationEntryPoint();
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sessions -> sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(PUBLIC_REQUESTS).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/users/profile").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/users/profile").authenticated()
                        .requestMatchers("/api/users", "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/roles", "/api/admin/game-history",
                                "/api/admin/statistics").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/questions/by-level/*").hasAnyRole("ADMIN", "PLAYER")
                        .requestMatchers("/api/questions", "/api/questions/**", "/api/answers/**", "/api/difficulties").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/game-sessions").hasRole("PLAYER")
                        .requestMatchers(HttpMethod.GET, "/api/prizes", "/api/prizes/**").authenticated()
                        .requestMatchers("/api/prizes", "/api/prizes/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/game-history").hasRole("PLAYER")
                        .anyRequest().authenticated())
                .exceptionHandling(errors -> errors.accessDeniedHandler((request, response, exception) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    writeMessage(response, "Bạn không có quyền thực hiện thao tác này.");
                }))
                .oauth2ResourceServer(oauth -> oauth
                        .bearerTokenResolver(request -> PUBLIC_REQUESTS.matches(request)
                                ? null : resolver.resolve(request))
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(token -> authenticateSession(token, tokens)))
                        .authenticationEntryPoint((request, response, exception) -> {
                            challenge.commence(request, response, exception);
                            writeMessage(response, "Phiên đăng nhập không hợp lệ hoặc đã hết hạn.");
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
    JwtDecoder jwtDecoder(SecretKey key) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(AuthService.TOKEN_ISSUER));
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

    private static JwtAuthenticationToken authenticateSession(Jwt jwt, AuthTokenRepository tokens) {
        String subject = jwt.getSubject();
        if (jwt.getId() == null || subject == null || !subject.matches("[1-9][0-9]{0,18}")) {
            throw new InvalidBearerTokenException("Invalid session");
        }
        Long userId;
        try {
            userId = Long.valueOf(subject);
        } catch (NumberFormatException exception) {
            throw new InvalidBearerTokenException("Invalid session");
        }
        String role = tokens.findActiveSessionRole(jwt.getId(), userId, Instant.now())
                .orElseThrow(() -> new InvalidBearerTokenException("Invalid session"));
        var authority = new SimpleGrantedAuthority("ROLE_" + role.toUpperCase(Locale.ROOT));
        return new JwtAuthenticationToken(jwt, List.of(authority));
    }

    private static void writeMessage(HttpServletResponse response, String message) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
