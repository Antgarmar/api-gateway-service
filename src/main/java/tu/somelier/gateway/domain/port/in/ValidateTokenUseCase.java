package tu.somelier.gateway.domain.port.in;

import tu.somelier.gateway.domain.model.JwtClaims;

public interface ValidateTokenUseCase {
    JwtClaims validate(String token);
}
