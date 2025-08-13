package br.com.fiap.ifome.controller;

import br.com.fiap.ifome.config.JwtUtil;
import br.com.fiap.ifome.dto.LoginDTO;
import br.com.fiap.ifome.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
public class LoginController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping
    public ResponseEntity<?> login(@RequestBody @Valid LoginDTO loginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsuario(), loginDTO.getSenha())
            );
            // Buscar o usuário apenas pelo login informado
            var usuario = usuarioService.buscarPorLogin(loginDTO.getUsuario());
            if (usuario == null) {
                return ResponseEntity.status(401).body(java.util.Collections.singletonMap("error", "Usuário ou senha inválidos"));
            }
            String token = jwtUtil.generateToken(usuario.getLogin());
            return ResponseEntity.ok().body(java.util.Collections.singletonMap("token", token));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body(java.util.Collections.singletonMap("error", "Usuário ou senha inválidos"));
        }
    }
}
