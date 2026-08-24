package tu.somelier.gateway.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class RateLimitingConfig {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingConfig.class);
    private static final long WINDOW_MILLIS = 60_000L;

    @Value("${rate-limit.requests-per-minute:100}")
    private int requestsPerMinute;

    @Bean
    public GlobalFilter rateLimitingFilter() {
        ConcurrentHashMap<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
        ConcurrentHashMap<String, Long> windowStart = new ConcurrentHashMap<>();

        return new OrderedGlobalFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                String clientIp = resolveClientIp(exchange);
                long now = System.currentTimeMillis();
                long window = windowStart.computeIfAbsent(clientIp, key -> now);

                if (now - window >= WINDOW_MILLIS) {
                    windowStart.put(clientIp, now);
                    requestCounts.put(clientIp, new AtomicInteger(0));
                }

                int count = requestCounts.computeIfAbsent(clientIp, key -> new AtomicInteger(0))
                        .incrementAndGet();

                if (count > requestsPerMinute) {
                    log.warn("[RATE LIMIT] IP {} exceeded {} req/min", clientIp, requestsPerMinute);
                    exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                    return exchange.getResponse().setComplete();
                }

                return chain.filter(exchange);
            }

            private String resolveClientIp(ServerWebExchange exchange) {
                String forwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
                if (forwardedFor != null && !forwardedFor.isBlank()) {
                    return forwardedFor.split(",")[0].trim();
                }

                InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();
                return remoteAddress != null ? remoteAddress.getAddress().getHostAddress() : "unknown";
            }
        };
    }

    private abstract static class OrderedGlobalFilter implements GlobalFilter, Ordered {
        @Override
        public int getOrder() {
            return Ordered.HIGHEST_PRECEDENCE;
        }
    }
}
