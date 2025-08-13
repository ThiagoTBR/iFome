package br.com.fiap.ifome.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    @InjectMocks
    private JwtUtil jwtUtil;

    private String secret = "mySecretKey";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        jwtUtil = new JwtUtil();
    }

    @Test
    void generateAndValidateToken() {
        UserDetails userDetails = User.withUsername("user1").password("pass").authorities("USER").build();
        String token = jwtUtil.generateToken(userDetails.getUsername());
        assertNotNull(token);
        assertTrue(jwtUtil.validateToken(token, userDetails.getUsername()));
        assertEquals("user1", jwtUtil.extractUsername(token));
    }

    @Test
    void extractExpiration() {
        UserDetails userDetails = User.withUsername("user2").password("pass").authorities("USER").build();
        String token = jwtUtil.generateToken(userDetails.getUsername());
        Date expiration = jwtUtil.extractExpiration(token);
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }
}
