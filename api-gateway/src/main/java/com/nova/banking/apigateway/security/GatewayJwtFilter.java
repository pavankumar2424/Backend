package com.nova.banking.apigateway.security;

import org.springframework.stereotype.Component;
import org.springframework.cloud.gateway.filter.*;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import reactor.core.publisher.Mono;
import org.springframework.http.HttpStatus;

@Component
public class GatewayJwtFilter implements GlobalFilter, Ordered {
	//private final javax.crypto.SecretKey key;

//	public GatewayJwtFilter(@Value("${jwt.secret-base64}") String secret) {
//		byte[] b = Base64.getDecoder().decode(secret);
//		if (b.length < 32)
//			throw new IllegalArgumentException("JWT key too short");
//		key = Keys.hmacShaKeyFor(b);
//	}
	
	private final JwtUtil jwtUtil;
	
	public GatewayJwtFilter(JwtUtil jwtUtil) {
		super();
		this.jwtUtil = jwtUtil;
	}

	@Override
	public int getOrder() {
		return -1;
	}

	@Override
	public Mono<Void> filter(org.springframework.web.server.ServerWebExchange ex, GatewayFilterChain chain) {
		String path = ex.getRequest().getPath().value();
		if (path.equals("/api/auth/login") || path.equals("/api/auth/register") || path.equals("/actuator/health"))
			return chain.filter(ex);
		String header = ex.getRequest().getHeaders().getFirst("Authorization");
//		try {
//			if (header == null || !header.startsWith("Bearer "))
//				throw new IllegalArgumentException();
//			Jwts.parser().verifyWith(key).requireIssuer("bank-auth").build().parseSignedClaims(header.substring(7));
//		} catch (Exception e) {
//			ex.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//			return ex.getResponse().setComplete();
//		}
		
		if (header == null || !header.startsWith("Bearer ")) {
            ex.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return ex.getResponse().setComplete();
        }
 
        // Strip the "Bearer " prefix (first 7 characters) to isolate the raw JWT string.
        String token = header.substring(7);
 
        // Validate the token's signature and expiration; reject with 401 if invalid.
        if (!jwtUtil.validateToken(token)) {
            ex.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return ex.getResponse().setComplete();
        }
		return chain.filter(ex);
	}
}