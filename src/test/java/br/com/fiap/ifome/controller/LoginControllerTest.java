package br.com.fiap.ifome.controller;

import br.com.fiap.ifome.config.JwtUtil;
import br.com.fiap.ifome.dto.LoginDTO;
import br.com.fiap.ifome.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoginControllerTest {

    @Mock
    private UsuarioService usuarioService;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private LoginController loginController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void login_DeveRetornarTokenQuandoAutenticacaoValida() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsuario("user@email.com");
        loginDTO.setSenha("123");
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        br.com.fiap.ifome.model.Usuario usuario = new br.com.fiap.ifome.model.Usuario();
        usuario.setLogin("user@email.com");
        when(usuarioService.buscarPorLogin(anyString())).thenReturn(usuario);
        when(jwtUtil.generateToken(anyString())).thenReturn("token123");
        ResponseEntity<?> response = loginController.login(loginDTO);
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof java.util.Map);
        assertEquals("token123", ((java.util.Map<?, ?>)response.getBody()).get("token"));
    }

    @Test
    void login_DeveRetornar401QuandoAutenticacaoFalha() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsuario("user@email.com");
        loginDTO.setSenha("errada");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Credenciais inválidas"));
        ResponseEntity<?> response = loginController.login(loginDTO);
        assertEquals(401, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof java.util.Map);
        assertEquals("Usuário ou senha inválidos", ((java.util.Map<?, ?>)response.getBody()).get("error"));
    }
}
