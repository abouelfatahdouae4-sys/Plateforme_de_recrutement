package ma.emsi.recrutement.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Vérifie le jeton JWT de chaque requête et transmet l'identité de l'utilisateur
 * aux microservices via les en-têtes X-User-*. Les en-têtes envoyés par le client
 * sont toujours supprimés : seuls ceux posés par la gateway font foi.
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    /** Routes accessibles sans connexion, toutes méthodes. */
    private static final List<String> PUBLIC_ANY = List.of("/api/auth/**");

    /** Routes accessibles sans connexion en lecture (GET). */
    private static final List<String> PUBLIC_GET = List.of(
            "/api/offres", "/api/offres/*",
            "/api/reviews/classement", "/api/reviews/association/*",
            "/api/users/associations", "/api/users/associations/*");

    private final SecretKey key;

    public JwtAuthenticationFilter(@Value("${app.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // On supprime toujours les en-têtes d'identité venant du client
        ServerHttpRequest.Builder builder = request.mutate().headers(h -> {
            h.remove("X-User-Id");
            h.remove("X-User-Role");
            h.remove("X-User-Name");
            h.remove("X-User-Email");
            h.remove("X-User-Valide");
        });

        String auth = request.getHeaders().getFirst("Authorization");
        boolean isPublic = request.getMethod() == HttpMethod.OPTIONS
                || PUBLIC_ANY.stream().anyMatch(p -> MATCHER.match(p, path))
                || (request.getMethod() == HttpMethod.GET && PUBLIC_GET.stream().anyMatch(p -> MATCHER.match(p, path)));

        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                Claims claims = Jwts.parser().verifyWith(key).build()
                        .parseSignedClaims(auth.substring(7)).getPayload();
                builder.header("X-User-Id", claims.getSubject())
                        .header("X-User-Role", String.valueOf(claims.get("role")))
                        .header("X-User-Name", encode(String.valueOf(claims.get("nom"))))
                        .header("X-User-Email", String.valueOf(claims.get("email")))
                        .header("X-User-Valide", String.valueOf(claims.get("valide")));
            } catch (JwtException | IllegalArgumentException e) {
                if (!isPublic) {
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }
            }
        } else if (!isPublic) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        return chain.filter(exchange.mutate().request(builder.build()).build());
    }

    /** Les en-têtes HTTP n'acceptent que l'ASCII : on encode les noms accentués. */
    private static String encode(String value) {
        return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
