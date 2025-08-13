package br.com.fiap.ifome.service;

import br.com.fiap.ifome.dto.UsuarioCriacaoDTO;
import br.com.fiap.ifome.model.Usuario;
import br.com.fiap.ifome.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void criarUsuario_DeveCriarUsuarioQuandoLoginNaoExiste() {
        UsuarioCriacaoDTO dto = new UsuarioCriacaoDTO();
        dto.setLogin("user1");
        dto.setSenha("senha123"); // Adiciona senha para evitar IllegalArgumentException
        when(usuarioRepository.findByLogin("user1")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        Usuario usuario = usuarioService.criarUsuario(dto);
        assertEquals("user1", usuario.getLogin());
    }

    @Test
    void criarUsuario_DeveLancarExcecaoQuandoLoginExiste() {
        UsuarioCriacaoDTO dto = new UsuarioCriacaoDTO();
        dto.setLogin("user1");
        when(usuarioRepository.findByLogin("user1")).thenReturn(Optional.of(new Usuario()));
        assertThrows(ResponseStatusException.class, () -> usuarioService.criarUsuario(dto));
    }

    @Test
    void criarUsuario_DeveLancarExcecaoQuandoEmailExiste() {
        UsuarioCriacaoDTO dto = new UsuarioCriacaoDTO();
        dto.setLogin("user2");
        dto.setEmail("email@teste.com");
        dto.setSenha("senha123");
        when(usuarioRepository.findByLogin("user2")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("email@teste.com")).thenReturn(Optional.of(new Usuario()));
        assertThrows(ResponseStatusException.class, () -> usuarioService.criarUsuario(dto));
    }

    @Test
    void listarUsuarios_DeveRetornarLista() {
        when(usuarioRepository.findAll()).thenReturn(java.util.List.of(new Usuario()));
        assertFalse(usuarioService.listarUsuarios().isEmpty());
    }

    @Test
    void buscarUsuarioPorId_DeveRetornarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        Optional<Usuario> result = usuarioService.buscarUsuarioPorId(1L);
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void buscarUsuarioPorId_NaoEncontrado() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());
        Optional<Usuario> result = usuarioService.buscarUsuarioPorId(2L);
        assertTrue(result.isEmpty());
    }

    @Test
    void atualizarUsuario_DeveAtualizarQuandoExiste() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("user1"); // Necessário para evitar NPE
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user1");
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        var dto = new br.com.fiap.ifome.dto.UsuarioAtualizacaoDTO();
        dto.setNome("Novo Nome");
        dto.setEmail("novo@email.com");
        dto.setEndereco(null);
        Usuario atualizado = usuarioService.atualizarUsuario(1L, dto);
        assertEquals("Novo Nome", atualizado.getNome());
        assertEquals("novo@email.com", atualizado.getEmail());
    }

    @Test
    void atualizarUsuario_NaoEncontrado() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
        var dto = new br.com.fiap.ifome.dto.UsuarioAtualizacaoDTO();
        assertThrows(ResponseStatusException.class, () -> usuarioService.atualizarUsuario(99L, dto));
    }

    @Test
    void atualizarUsuario_DeveLancarForbiddenQuandoOutroUsuarioTentaAlterar() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("user1");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user2");
        SecurityContextHolder.getContext().setAuthentication(auth);
        var dto = new br.com.fiap.ifome.dto.UsuarioAtualizacaoDTO();
        assertThrows(ResponseStatusException.class, () -> usuarioService.atualizarUsuario(1L, dto));
    }

    @Test
    void atualizarUsuario_DevePermitirQuandoUsuarioLogadoForOMesmo() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("user1");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user1");
        SecurityContextHolder.getContext().setAuthentication(auth);
        var dto = new br.com.fiap.ifome.dto.UsuarioAtualizacaoDTO();
        dto.setNome("Novo Nome");
        dto.setEmail("novo@email.com");
        dto.setEndereco(null);
        Usuario atualizado = usuarioService.atualizarUsuario(1L, dto);
        assertEquals("Novo Nome", atualizado.getNome());
    }

    @Test
    void deletarUsuario_DeveDeletarQuandoExiste() {
        // Ajuste: mocka busca por id e login para simular admin logado
        Usuario usuarioParaDeletar = new Usuario();
        usuarioParaDeletar.setId(2L);
        usuarioParaDeletar.setLogin("user2");
        Usuario usuarioLogado = new Usuario();
        usuarioLogado.setLogin("admin");
        usuarioLogado.setAdministrador(true);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioParaDeletar));
        when(usuarioRepository.findByLogin("admin")).thenReturn(Optional.of(usuarioLogado));
        doNothing().when(usuarioRepository).deleteById(2L);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");
        SecurityContextHolder.getContext().setAuthentication(auth);
        assertDoesNotThrow(() -> usuarioService.deletarUsuario(2L));
    }

    @Test
    void deletarUsuario_NaoEncontrado() {
        when(usuarioRepository.existsById(2L)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> usuarioService.deletarUsuario(2L));
    }

    @Test
    void trocarSenha_DeveTrocarQuandoValido() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("user1");
        // Simula senha já criptografada
        usuario.setSenha(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("senhaAtual"));
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user1");
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        br.com.fiap.ifome.dto.TrocaSenhaDTO dto = new br.com.fiap.ifome.dto.TrocaSenhaDTO();
        dto.setSenhaAtual("senhaAtual");
        dto.setNovaSenha("novaSenha");
        dto.setConfirmacaoSenha("novaSenha");
        String msg = usuarioService.trocarSenha(1L, dto);
        assertEquals("Senha alterada com sucesso!", msg);
    }

    @Test
    void trocarSenha_SenhaAtualIncorreta() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("user1"); // Necessário para evitar NPE
        usuario.setSenha("senhaAtual");
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user1");
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        br.com.fiap.ifome.dto.TrocaSenhaDTO dto = new br.com.fiap.ifome.dto.TrocaSenhaDTO();
        dto.setSenhaAtual("errada");
        dto.setNovaSenha("novaSenha");
        dto.setConfirmacaoSenha("novaSenha");
        assertThrows(ResponseStatusException.class, () -> usuarioService.trocarSenha(1L, dto));
    }

    @Test
    void trocarSenha_ConfirmacaoIncorreta() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("user1"); // Necessário para evitar NPE
        usuario.setSenha("senhaAtual");
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user1");
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        br.com.fiap.ifome.dto.TrocaSenhaDTO dto = new br.com.fiap.ifome.dto.TrocaSenhaDTO();
        dto.setSenhaAtual("senhaAtual");
        dto.setNovaSenha("novaSenha");
        dto.setConfirmacaoSenha("outraSenha");
        assertThrows(ResponseStatusException.class, () -> usuarioService.trocarSenha(1L, dto));
    }

    @Test
    void trocarSenha_DeveLancarForbiddenQuandoOutroUsuarioTentaAlterar() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("user1");
        // Simula senha já criptografada
        usuario.setSenha(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("senhaAtual"));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user2");
        SecurityContextHolder.getContext().setAuthentication(auth);
        br.com.fiap.ifome.dto.TrocaSenhaDTO dto = new br.com.fiap.ifome.dto.TrocaSenhaDTO();
        dto.setSenhaAtual("senhaAtual");
        dto.setNovaSenha("novaSenha");
        dto.setConfirmacaoSenha("novaSenha");
        assertThrows(ResponseStatusException.class, () -> usuarioService.trocarSenha(1L, dto));
    }

    @Test
    void trocarSenha_DevePermitirQuandoUsuarioLogadoForOMesmo() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("user1");
        // Simula senha já criptografada
        usuario.setSenha(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("senhaAtual"));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user1");
        SecurityContextHolder.getContext().setAuthentication(auth);
        br.com.fiap.ifome.dto.TrocaSenhaDTO dto = new br.com.fiap.ifome.dto.TrocaSenhaDTO();
        dto.setSenhaAtual("senhaAtual");
        dto.setNovaSenha("novaSenha");
        dto.setConfirmacaoSenha("novaSenha");
        String msg = usuarioService.trocarSenha(1L, dto);
        assertEquals("Senha alterada com sucesso!", msg);
    }

    @Test
    void deletarUsuario_DeveLancarForbiddenSeNaoForAdmin() {
        Usuario usuarioParaDeletar = new Usuario();
        usuarioParaDeletar.setId(2L);
        usuarioParaDeletar.setLogin("user2");
        Usuario usuarioLogado = new Usuario();
        usuarioLogado.setLogin("user1");
        usuarioLogado.setAdministrador(false);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioParaDeletar));
        when(usuarioRepository.findByLogin("user1")).thenReturn(Optional.of(usuarioLogado));
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user1");
        SecurityContextHolder.getContext().setAuthentication(auth);
        assertThrows(ResponseStatusException.class, () -> usuarioService.deletarUsuario(2L));
    }

    @Test
    void deletarUsuario_DeveLancarForbiddenSeTentarDeletarProprioUsuario() {
        Usuario usuarioParaDeletar = new Usuario();
        usuarioParaDeletar.setId(1L);
        usuarioParaDeletar.setLogin("admin");
        Usuario usuarioLogado = new Usuario();
        usuarioLogado.setLogin("admin");
        usuarioLogado.setAdministrador(true);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioParaDeletar));
        when(usuarioRepository.findByLogin("admin")).thenReturn(Optional.of(usuarioLogado));
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");
        SecurityContextHolder.getContext().setAuthentication(auth);
        assertThrows(ResponseStatusException.class, () -> usuarioService.deletarUsuario(1L));
    }

    @Test
    void deletarUsuario_DevePermitirSeForAdminEOutroUsuario() {
        Usuario usuarioParaDeletar = new Usuario();
        usuarioParaDeletar.setId(2L);
        usuarioParaDeletar.setLogin("user2");
        Usuario usuarioLogado = new Usuario();
        usuarioLogado.setLogin("admin");
        usuarioLogado.setAdministrador(true);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioParaDeletar));
        when(usuarioRepository.findByLogin("admin")).thenReturn(Optional.of(usuarioLogado));
        doNothing().when(usuarioRepository).deleteById(2L);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");
        SecurityContextHolder.getContext().setAuthentication(auth);
        assertDoesNotThrow(() -> usuarioService.deletarUsuario(2L));
    }

    @Test
    void loadUserByUsername_DeveRetornarPorLogin() {
        Usuario usuario = new Usuario();
        usuario.setLogin("user1");
        usuario.setSenha("senha123");
        when(usuarioRepository.findByLogin("user1")).thenReturn(Optional.of(usuario));
        var userDetails = usuarioService.loadUserByUsername("user1");
        assertEquals("user1", userDetails.getUsername());
    }

    @Test
    void loadUserByUsername_NaoEncontrado() {
        when(usuarioRepository.findByLogin("naoexiste")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("naoexiste")).thenReturn(Optional.empty());
        assertThrows(org.springframework.security.core.userdetails.UsernameNotFoundException.class, () -> usuarioService.loadUserByUsername("naoexiste"));
    }
}
