package com.taskflow.api.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class JwtProviderTest {

    private static final String TEST_SECRET = "ClaveSecretaSuperSeguraParaTaskFlowApi2026!";

    @Test
    void generatesAndValidatesJwtTokenForUser() {
        JwtProvider jwtProvider = new JwtProvider(TEST_SECRET, 28800000L);
        UserDetails user = new User("juanperez", "encoded", List.of(new SimpleGrantedAuthority("ROLE_USER")));

        String token = jwtProvider.generateToken(Map.of("role", "USER"), user);

        assertThat(token).isNotBlank();
        assertThat(jwtProvider.validateToken(token)).isTrue();
        assertThat(jwtProvider.getUsernameFromToken(token)).isEqualTo("juanperez");
        assertThat(jwtProvider.isTokenValid(token, user)).isTrue();
    }

    @Test
    void rejectsInvalidOrDifferentUserTokens() {
        JwtProvider jwtProvider = new JwtProvider(TEST_SECRET, 28800000L);
        UserDetails owner = new User("juanperez", "encoded", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        UserDetails other = new User("otropedro", "encoded", List.of(new SimpleGrantedAuthority("ROLE_USER")));

        String token = jwtProvider.generateToken(owner.getUsername());

        assertThat(jwtProvider.isTokenValid(token, other)).isFalse();
        assertThat(jwtProvider.validateToken("token.invalido.firmado")).isFalse();
    }
}
