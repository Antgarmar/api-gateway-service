package tu.somelier.gateway.domain.port.out;

import tu.somelier.gateway.domain.model.JwtClaims;

public interface TokenValidatorPort {
    JwtClaims parseToken(String token);

    boolean isTokenValid(String token);
}
