package br.com.fiap.ifome.controller;

import br.com.fiap.ifome.dto.UsuarioAtualizacaoDTO;
import br.com.fiap.ifome.dto.UsuarioCriacaoDTO;
import br.com.fiap.ifome.model.Usuario;
import br.com.fiap.ifome.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void criarUsuario_DeveRetornarCreated() {
        UsuarioCriacaoDTO dto = new UsuarioCriacaoDTO();
        Usuario usuario = new Usuario();
        when(usuarioService.criarUsuario(dto)).thenReturn(usuario);
        ResponseEntity<Usuario> response = usuarioController.criarUsuario(dto);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(usuario, response.getBody());
    }

    @Test
    void listarUsuarios_DeveRetornarLista() {
        List<Usuario> usuarios = Arrays.asList(new Usuario(), new Usuario());
        when(usuarioService.listarUsuarios()).thenReturn(usuarios);
        ResponseEntity<List<Usuario>> response = usuarioController.listarUsuarios();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
    }

    @Test
    void buscarUsuarioPorId_Encontrado() {
        Usuario usuario = new Usuario();
        when(usuarioService.buscarUsuarioPorId(1L)).thenReturn(Optional.of(usuario));
        ResponseEntity<Usuario> response = usuarioController.buscarUsuarioPorId(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(usuario, response.getBody());
    }

    @Test
    void buscarUsuarioPorId_NaoEncontrado() {
        when(usuarioService.buscarUsuarioPorId(1L)).thenReturn(Optional.empty());
        ResponseEntity<Usuario> response = usuarioController.buscarUsuarioPorId(1L);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void atualizarUsuario_DeveRetornarUsuarioAtualizado() {
        UsuarioAtualizacaoDTO dto = new UsuarioAtualizacaoDTO();
        Usuario usuario = new Usuario();
        when(usuarioService.atualizarUsuario(1L, dto)).thenReturn(usuario);
        ResponseEntity<Usuario> response = usuarioController.atualizarUsuario(1L, dto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(usuario, response.getBody());
    }

    @Test
    void deletarUsuario_DeveRetornarNoContent() {
        doNothing().when(usuarioService).deletarUsuario(1L);
        ResponseEntity<Void> response = usuarioController.deletarUsuario(1L);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
    }
}

