package com.c0lap5o.JWTAuthenticationBackend.security.jwt;

import com.c0lap5o.JWTAuthenticationBackend.model.UserDetailsImpl;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;

/**
 * Utility class for handling JWT tokens, including generation, validation, and extraction of user details.
 */
@Slf4j
@Component
public class JwtUtils {

    /**
     * The secret key used for signing and verifying JWT tokens.
     */
    @Value("${app.jwt.jwtsecret}")
    private String jwtSecret;

    /**
     * The expiration time in milliseconds for JWT tokens.
     */
    @Value("${app.jwt.jwtExpirationMs:86400000}")
    private int jwtExpirationMs;

    /**
     * Expected issuer. If present, will be set on token and required on validation.
     */
    @Value("${app.jwt.issuer:web}")
    private String issuer;

    /**
     * Optional audience to include and/or require.
     */
    @Value("${app.jwt.audience:}")
    private String audience;

    /**
     * Clock skew in seconds allowed during parsing/validation.
     */
    @Value("${app.jwt.clockSkewSeconds:60}")
    private long clockSkewSeconds;

    /**
     * Algorithm to use: HS256 (default) or RS256.
     */
    @Value("${app.jwt.algorithm:HS256}")
    private String algorithm;

    /** RS256 keys in PEM (Base64 without headers or full PEM). Optional unless algorithm=RS256 */
    @Value("${app.jwt.publicKeyPem:}")
    private String publicKeyPem;

    @Value("${app.jwt.privateKeyPem:}")
    private String privateKeyPem;

    /** Whether to include roles claim in access tokens (default false to minimize claims) */
    @Value("${app.jwt.includeRoles:false}")
    private boolean includeRoles;

    private Environment env;

    @Autowired
    public JwtUtils(Environment env) {
        this.env = env;
    }

    /**
     * Generates a JWT token for the given authentication object.
     *
     * @param authentication The authentication object containing the user details.
     * @return The generated JWT token.
     */
    public String generateJwtToken(Authentication authentication) {
        // Extract the user principal from the authentication object
        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        // Build and return the JWT token
        JwtBuilder builder = Jwts.builder()
                .subject(userPrincipal.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .id(UUID.randomUUID().toString())
                .issuer(issuer);

        if (includeRoles) {
            builder.claim("roles", userPrincipal.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList());
        }
        if (audience != null && !audience.isBlank()) {
            builder.audience().add(audience).and();
        }

        if ("RS256".equalsIgnoreCase(algorithm)) {
            return builder.signWith((PrivateKey) signingKey(), Jwts.SIG.RS256).compact();
        }
        // default HS256
        return builder.signWith((SecretKey) signingKey(), Jwts.SIG.HS256).compact();
    }

    /**
     * Returns the secret key used for signing and verifying JWT tokens.
     *
     * @return The secret key.
     */
    private SecretKey hmacKey() {
        // Decode the secret key from base64 and return it as a HMAC SHA key
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    private PrivateKey rsaPrivateKey() {
        try {
            String pem = normalizePem(privateKeyPem);
            byte[] der = Base64.getDecoder().decode(pem);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(der);
            return KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (Exception e) {
            throw new IllegalStateException("Invalid RSA private key for JWT", e);
        }
    }

    private PublicKey rsaPublicKey() {
        try {
            String pem = normalizePem(publicKeyPem);
            byte[] der = Base64.getDecoder().decode(pem);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(der);
            return KeyFactory.getInstance("RSA").generatePublic(spec);
        } catch (Exception e) {
            throw new IllegalStateException("Invalid RSA public key for JWT", e);
        }
    }

    private String normalizePem(String pem) {
        if (pem == null) return "";
        return pem.replaceAll("-----BEGIN (.*)-----", "")
                .replaceAll("-----END (.*)-----", "")
                .replaceAll("\r", "")
                .replaceAll("\n", "")
                .trim();
    }

    private Key signingKey() {
        if ("RS256".equalsIgnoreCase(algorithm)) {
            return rsaPrivateKey();
        }
        return hmacKey();
    }

    private Key verifyKey() {
        if ("RS256".equalsIgnoreCase(algorithm)) {
            return rsaPublicKey();
        }
        return hmacKey();
    }

    @Deprecated
    public boolean isTokenExpired(String token) {
        try {
            parseClaims(token);
            return false;
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    /**
     * Extracts the username from the given JWT token.
     *
     * @param token The JWT token.
     * @return The username extracted from the token.
     */
    public String getUserNameFromJwtToken(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Validates the given JWT token.
     *
     * @param authToken The JWT token to validate.
     * @return True if the token is valid, false otherwise.
     */
    public boolean validateJwtToken(String authToken) {
        try {
            parseClaims(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.error("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Parse and validate token returning Claims, enforcing signature, exp, nbf, issuer/audience and clock skew.
     */
    public Claims parseClaims(String token) {
        JwtParserBuilder parserBuilder = Jwts.parser();

        // Signature verification with a static key (no rotation yet)
        if ("RS256".equalsIgnoreCase(algorithm)) {
            parserBuilder = parserBuilder.verifyWith((PublicKey) verifyKey());
        } else {
            parserBuilder = parserBuilder.verifyWith((SecretKey) verifyKey());
        }

        // Clock skew
        if (clockSkewSeconds > 0) {
            parserBuilder = parserBuilder.clockSkewSeconds(clockSkewSeconds);
        }

        // Require issuer if configured
        if (issuer != null && !issuer.isBlank()) {
            parserBuilder = parserBuilder.requireIssuer(issuer);
        }

        JwtParser parser = parserBuilder.build();
        Jws<Claims> jws = parser.parseSignedClaims(token);
        Claims claims = jws.getPayload();

        // Optional audience check (support String or Collection)
        if (audience != null && !audience.isBlank()) {
            Object audClaim = claims.get("aud");
            boolean ok = false;
            if (audClaim instanceof String s) {
                ok = audience.equals(s);
            } else if (audClaim instanceof Collection<?> c) {
                ok = c.stream().anyMatch(v -> audience.equals(String.valueOf(v)));
            }
            if (!ok) {
                throw new JwtException("Unexpected audience");
            }
        }
        return claims;
    }

    /** Validate configuration on startup: in prod, fail fast if keys are missing */
    @jakarta.annotation.PostConstruct
    public void validateConfig() {
        boolean isProd = Arrays.asList(env.getActiveProfiles()).contains("prod");
        if ("RS256".equalsIgnoreCase(algorithm)) {
            if (isBlank(publicKeyPem) || isBlank(privateKeyPem)) {
                String msg = "JWT RS256 selected but keys are not configured";
                if (isProd) throw new IllegalStateException(msg);
                log.warn(msg);
            }
        } else { // HS256
            if (isBlank(jwtSecret)) {
                String msg = "JWT secret not configured";
                if (isProd) throw new IllegalStateException(msg);
                log.warn(msg);
            } else if (Decoders.BASE64.decode(jwtSecret).length < 32) { // 256-bit minimum
                log.warn("JWT secret is shorter than 256-bit; consider using a longer key");
            }
        }
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}