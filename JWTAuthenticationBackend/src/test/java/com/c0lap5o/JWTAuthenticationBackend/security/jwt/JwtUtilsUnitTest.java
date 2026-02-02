package com.c0lap5o.JWTAuthenticationBackend.security.jwt;

import com.c0lap5o.JWTAuthenticationBackend.model.UserDetailsImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;

import java.lang.reflect.Field;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
@ActiveProfiles("test")
class JwtUtilsUnitTest {
    private JwtUtils jwtUtils;

    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @BeforeEach
    void setup() {
        Environment env = Mockito.mock(Environment.class);
        Mockito.when(env.getActiveProfiles()).thenReturn(new String[]{"test"});
        jwtUtils = new JwtUtils(env);
        setField(jwtUtils, "algorithm", "HS256");
        setField(jwtUtils, "issuer", "web");
        setField(jwtUtils, "audience", "");
        setField(jwtUtils, "clockSkewSeconds", 60L);
        setField(jwtUtils, "includeRoles", false);
        // 32-byte base64 => 256-bit key
        setField(jwtUtils, "jwtSecret", "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=");
        setField(jwtUtils, "jwtExpirationMs", 300000); // 5 minutes
    }

    private UsernamePasswordAuthenticationToken authFor(String username) {
        UserDetailsImpl user = new UserDetailsImpl(
                1L,
                username,
                username+"@e.com",
                "pwd",
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                false, // credentialsExpired
                false, // locked
                true,  // enabled
                false  // firstLogin
        );
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }

    @Test
    void generateAndValidateToken_hs256_subjectExtracted() {
        String token = jwtUtils.generateJwtToken(authFor("bob"));
        assertThat(jwtUtils.validateJwtToken(token)).isTrue();
        assertThat(jwtUtils.getUserNameFromJwtToken(token)).isEqualTo("bob");
    }

    @Test
    void tamperedToken_isRejected() {
        String token = jwtUtils.generateJwtToken(authFor("eve"));
        // Tamper by changing last char
        String tampered = token.substring(0, token.length()-2) + "aa";
        assertThat(jwtUtils.validateJwtToken(tampered)).isFalse();
    }

    @Test
    void issuer_enforcedOnValidation() {
        String token = jwtUtils.generateJwtToken(authFor("alice"));
        // Change required issuer to something else to force failure
        setField(jwtUtils, "issuer", "other");
        assertThat(jwtUtils.validateJwtToken(token)).isFalse();
    }

    @Test
    void audience_includedAndEnforced() {
        // set audience and generate token
        setField(jwtUtils, "audience", "mobile");
        String token = jwtUtils.generateJwtToken(authFor("charlie"));
        // still "mobile" required -> ok
        assertThat(jwtUtils.validateJwtToken(token)).isTrue();
        // now change required audience to mismatch
        setField(jwtUtils, "audience", "web");
        assertThat(jwtUtils.validateJwtToken(token)).isFalse();
    }
}
