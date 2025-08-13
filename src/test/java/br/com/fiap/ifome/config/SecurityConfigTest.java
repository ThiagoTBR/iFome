package br.com.fiap.ifome.config;

import br.com.fiap.ifome.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SecurityConfigTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private JwtRequestFilter jwtRequestFilter;

    @InjectMocks
    private SecurityConfig securityConfig;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Usar reflexão para setar campos privados
        try {
            java.lang.reflect.Field usuarioServiceField = SecurityConfig.class.getDeclaredField("usuarioService");
            usuarioServiceField.setAccessible(true);
            usuarioServiceField.set(securityConfig, usuarioService);
            java.lang.reflect.Field jwtRequestFilterField = SecurityConfig.class.getDeclaredField("jwtRequestFilter");
            jwtRequestFilterField.setAccessible(true);
            jwtRequestFilterField.set(securityConfig, jwtRequestFilter);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testPasswordEncoder() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        assertNotNull(encoder);
        assertTrue(encoder instanceof BCryptPasswordEncoder);
        String rawPassword = "senha123";
        String encoded = encoder.encode(rawPassword);
        assertTrue(encoder.matches(rawPassword, encoded));
    }

    @Test
    void testFilterChain() throws Exception {
        HttpSecurity http = mock(HttpSecurity.class, RETURNS_DEEP_STUBS);
        when(http.csrf(any())).thenReturn(http);
        when(http.authorizeHttpRequests(any())).thenReturn(http);
        when(http.sessionManagement(any())).thenReturn(http);
        when(http.addFilterBefore(any(), any())).thenReturn(http);
        // Corrigir o tipo de retorno para DefaultSecurityFilterChain
        when(http.build()).thenReturn(mock(org.springframework.security.web.DefaultSecurityFilterChain.class));

        SecurityFilterChain chain = securityConfig.filterChain(http);
        assertNotNull(chain);
        verify(http).addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
    }

    @Test
    void testAuthenticationManager() throws Exception {
        HttpSecurity http = mock(HttpSecurity.class, RETURNS_DEEP_STUBS);
        AuthenticationManagerBuilder builder = mock(AuthenticationManagerBuilder.class);
        when(http.getSharedObject(AuthenticationManagerBuilder.class)).thenReturn(builder);
        // Corrigir mocks para encadeamento correto
        // O método userDetailsService retorna DaoAuthenticationConfigurer, então precisamos mockar esse fluxo
        var daoConfigurer = mock(org.springframework.security.config.annotation.authentication.configurers.userdetails.DaoAuthenticationConfigurer.class);
        when(builder.userDetailsService(usuarioService)).thenReturn(daoConfigurer);
        when(daoConfigurer.passwordEncoder(any(PasswordEncoder.class))).thenReturn(daoConfigurer);
        when(builder.build()).thenReturn(mock(AuthenticationManager.class));

        AuthenticationManager manager = securityConfig.authenticationManager(http);
        assertNotNull(manager);
        verify(builder).userDetailsService(usuarioService);
        verify(daoConfigurer).passwordEncoder(any(PasswordEncoder.class));
    }
}
