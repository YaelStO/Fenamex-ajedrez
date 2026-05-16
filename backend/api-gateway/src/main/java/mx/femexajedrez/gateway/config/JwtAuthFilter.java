package mx.femexajedrez.gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        HttpMethod method = exchange.getRequest().getMethod();

        if (isPublicPath(method, path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

            exchange.getAttributes().put("userId", claims.getSubject());
            exchange.getAttributes().put("role", claims.get("role", String.class));

            exchange = exchange.mutate()
                .request(r -> r.header("X-User-Id", claims.getSubject())
                    .header("X-User-Role", claims.get("role", String.class)))
                .build();

            return chain.filter(exchange);
        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }

    private boolean isPublicPath(HttpMethod method, String path) {
        if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) {
            return true;
        }

        if (method != HttpMethod.GET) {
            return false;
        }

        return path.equals("/api/posts/public")
            || path.matches("^/api/posts/\\d+$")
            || path.matches("^/api/posts/files/\\d+$")
            || path.equals("/api/ratings/search")
            || path.matches("^/api/ratings/search/[^/]+$")
            || path.equals("/api/ratings/download")
            || path.equals("/api/members/search")
            || path.matches("^/api/members/\\d+$")
            || path.matches("^/api/members/\\d+/credential$")
            || path.matches("^/api/members/files/\\d+$")
            || path.equals("/api/clubs")
            || path.matches("^/api/clubs/\\d+$")
            || path.matches("^/api/clubs/by-association/\\d+$")
            || path.equals("/api/clubs/associations")
            || path.matches("^/api/clubs/associations/\\d+$");
    }
}
