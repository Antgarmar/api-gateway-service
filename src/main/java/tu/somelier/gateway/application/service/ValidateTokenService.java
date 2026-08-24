package tu.somelier.gateway.application.service;

import org.springframework.stereotype.Service;
import tu.somelier.gateway.domain.model.JwtClaims;
import tu.somelier.gateway.domain.port.in.ValidateTokenUseCase;
import tu.somelier.gateway.domain.port.out.TokenValidatorPort;

@Service
public class ValidateTokenService implements ValidateTokenUseCase {

    private final TokenValidatorPort tokenValidatorPort;

    public ValidateTokenService(TokenValidatorPort tokenValidatorPort) {
        this.tokenValidatorPort = tokenValidatorPort;
    }

    @Override
    public JwtClaims validate(String token) {
        if (!tokenValidatorPort.isTokenValid(token)) {
            throw new IllegalArgumentException("Invalid or expired JWT token");
        }
        return tokenValidatorPort.parseToken(token);
    }
}
