package vn.hoidanit.springsieutoc.config;

import java.beans.JavaBean;
import java.net.Authenticator;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties.Lettuce.Cluster.Refresh;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
// import com.nimbusds.jose.jwk.source.getSecretKey;

import org.springframework.security.core.Authentication;
import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.helper.exception.ResourceNotFoundException;
import vn.hoidanit.springsieutoc.model.RefreshToken;
import vn.hoidanit.springsieutoc.model.User;
import vn.hoidanit.springsieutoc.model.dto.ExchangeTokenResponse;
import vn.hoidanit.springsieutoc.model.dto.LoginResponseDTO;
import vn.hoidanit.springsieutoc.service.RefreshTokenService;

@Configuration
@RequiredArgsConstructor
public class JwtService {
    public static final MacAlgorithm JWT_ALGORITHM = MacAlgorithm.HS256;

    private final JwtEncoder jwtEncoder;

    private final RefreshTokenService refreshTokenService;

    @Value("${hoidanit.jwt.access-token-validity-in-seconds}")
    private String accessTokenExpiration;

    @Value("${hoidanit.jwt.refresh-token-validity-in-seconds}")
    private String refreshTokenExpiration;

    public String getScope(Authentication authentication) {
        if (authentication != null) {
            // ghép các quyền thành 1 string : "ROLE_USER ROLE_ADMIN"
            String scope = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.joining(" "));
            return scope;
        }
        return "UNKNOWN";
    }

    public String createAccessToken(org.springframework.security.core.Authentication authentication, int userId) {
        Instant now = Instant.now();
        Instant validity = now.plus(Long.valueOf(this.accessTokenExpiration), ChronoUnit.SECONDS);
        String scope = this.getScope(authentication);
        JwtClaimsSet claims = JwtClaimsSet.builder().issuedAt(now).expiresAt(validity)
                .subject(authentication.getName())
                .claim("id", userId)
                .claim("scope", scope).build();

        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();

        return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }

    public String generateSecureToken() {
        byte[] randomBytes = new byte[64]; // 512 bits
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    public String createRefreshToken(User user) {
        // todo: save RF to db
        Instant now = Instant.now();
        Instant validity = now.plus(Long.valueOf(this.refreshTokenExpiration), ChronoUnit.SECONDS);
        String token = generateSecureToken();
        RefreshToken rf = new RefreshToken();

        rf.setCreatedAt(now);
        rf.setExpiredAt(validity);
        rf.setToken(token);
        rf.setUser(user);
        this.refreshTokenService.createRefreshToken(rf);
        return token;
    }

    public ExchangeTokenResponse handleExchangeToken(String inputToken) {
        // check refresh token in db
        RefreshToken currentRefreshToken = this.refreshTokenService.findByToken(inputToken);

        // validate token
        Instant now = Instant.now();
        if (now.isAfter(currentRefreshToken.getExpiredAt())) {
            throw new ResourceNotFoundException("Refresh token đã hết hạn");

        }

        // create new token

        User currentUser = currentRefreshToken.getUser();
        String newRefreshToken = this.createRefreshToken(currentUser);

        Instant validity = now.plus(Long.valueOf(this.accessTokenExpiration), ChronoUnit.SECONDS);
        String scope = "ROLE_" + currentUser.getRole().getName();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuedAt(now).expiresAt(validity)
                .subject(currentUser.getEmail())
                .claim("id", currentUser.getId())
                .claim("scope", scope).build();

        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();

        String accessToken = this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();

        ExchangeTokenResponse exToken = new ExchangeTokenResponse();
        exToken.setAccessToken(accessToken);
        exToken.setRefreshToken(newRefreshToken);
        exToken.setUser(new LoginResponseDTO.UserLogin(currentUser.getId(), currentUser.getEmail(), scope));

        // delele old refreshToken
        this.refreshTokenService.deleteById(currentRefreshToken.getId());

        return exToken;
    }

}
