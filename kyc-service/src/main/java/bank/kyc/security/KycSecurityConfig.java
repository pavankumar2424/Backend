package bank.kyc.security;

import bank.kyc.support.Support;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@EnableMethodSecurity
public class KycSecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, KycAuthenticationFilter authenticationFilter)
        throws Exception {
        return http.csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**", "/error").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())
            .addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    KycAuthenticationFilter authenticationFilter(
        @Value("${app.jwt.secret:}") String jwtSecret,
        @Value("${app.internal-secret:}") String internalSecret) {
        return new KycAuthenticationFilter(jwtSecret, internalSecret);
    }

    @Bean
    Support.Audit audit(JdbcTemplate jdbcTemplate) {
        return (actorId, action, resourceId) -> jdbcTemplate.update(
            "insert into audit_events (id, actor_id, action, resource_id, created_at) values (?, ?, ?, ?, ?)",
            Support.id(), actorId, action, resourceId, Timestamp.from(Instant.now()));
    }

    static final class KycAuthenticationFilter extends OncePerRequestFilter {
        private final String jwtSecret;
        private final String internalSecret;

        KycAuthenticationFilter(String jwtSecret, String internalSecret) {
            this.jwtSecret = jwtSecret;
            this.internalSecret = internalSecret;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                        FilterChain filterChain) throws ServletException, IOException {
            String suppliedInternalSecret = request.getHeader("X-Internal-Secret");
            if (request.getRequestURI().startsWith("/internal/")
                && internalSecret.length() > 0 && internalSecret.equals(suppliedInternalSecret)) {
                SecurityContextHolder.getContext().setAuthentication(authentication(
                    "internal", List.of("ROLE_INTERNAL")));
            } else {
                authenticateBearer(request);
            }
            filterChain.doFilter(request, response);
        }

        private void authenticateBearer(HttpServletRequest request) {

            String header = request.getHeader("Authorization");

            if (header == null || !header.startsWith("Bearer ")) {
                System.out.println("KYC JWT: Authorization header missing");
                return;
            }

            if (jwtSecret == null || jwtSecret.length() < 32) {
                System.out.println("KYC JWT: JWT_SECRET not configured correctly");
                return;
            }

            try {
                SecretKey key = Keys.hmacShaKeyFor(
                        jwtSecret.getBytes(StandardCharsets.UTF_8));

                Claims claims = Jwts.parser()
                        .verifyWith(key)
                        .requireIssuer("nova-training-bank")
                        .build()
                        .parseSignedClaims(header.substring(7))
                        .getPayload();

                String subject = claims.getSubject();

                if (subject == null || subject.isBlank()) {
                    System.out.println("KYC JWT: Subject missing");
                    return;
                }

                SecurityContextHolder.getContext().setAuthentication(
                        authentication(subject, authorities(claims)));

                System.out.println("KYC JWT: Authentication successful");

            } catch (RuntimeException ex) {

                SecurityContextHolder.clearContext();

                System.out.println(
                        "KYC JWT validation failed: "
                        + ex.getClass().getSimpleName());
            }
        }

        private static UsernamePasswordAuthenticationToken authentication(String subject,
                                                                          Collection<String> authorities) {
            return new UsernamePasswordAuthenticationToken(subject, null,
                authorities.stream().map(SimpleGrantedAuthority::new).toList());
        }

        private static List<String> authorities(Claims claims) {
            Object roles = claims.get("roles");
            if (roles == null) roles = claims.get("role");
            List<String> result = new ArrayList<>();
            if (roles instanceof Collection<?> values) {
                values.forEach(value -> addRole(result, String.valueOf(value)));
            } else if (roles != null) {
                for (String value : String.valueOf(roles).split(",")) addRole(result, value.trim());
            }
            return result;
        }

        private static void addRole(List<String> roles, String role) {
            if (!role.isBlank()) roles.add(role.startsWith("ROLE_") ? role : "ROLE_" + role);
        }
    }
}
