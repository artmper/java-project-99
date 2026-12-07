package hexlet.code.app.util;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
public class JWTUtils {
    @Autowired private JwtEncoder encoder;

    public String generateToken(String userId) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().subject(userId).issuedAt(now)
            .expiresAt(now.plus(1, ChronoUnit.HOURS)).build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }
}
