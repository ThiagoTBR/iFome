package br.com.fiap.ifome.service;

import br.com.fiap.ifome.dto.LoginDTO;
import br.com.fiap.ifome.dto.TrocaSenhaDTO;
import br.com.fiap.ifome.dto.UsuarioAtualizacaoDTO;
import br.com.fiap.ifome.dto.UsuarioCriacaoDTO;
import br.com.fiap.ifome.model.Usuario;
import br.com.fiap.ifome.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.springframework.http.HttpStatus.*;

@Service
public class UsuarioService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public Usuario criarUsuario(UsuarioCriacaoDTO usuarioCriacaoDTO) {
        if (usuarioRepository.findByLogin(usuarioCriacaoDTO.getLogin()).isPresent()) {
            throw new ResponseStatusException(CONFLICT, "Login já cadastrado");
        }
        if (usuarioRepository.findByEmail(usuarioCriacaoDTO.getEmail()).isPresent()) {
            throw new ResponseStatusException(CONFLICT, "E-mail já cadastrado");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(usuarioCriacaoDTO.getNome());
        usuario.setEmail(usuarioCriacaoDTO.getEmail());
        usuario.setLogin(usuarioCriacaoDTO.getLogin());
        usuario.setSenha(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(usuarioCriacaoDTO.getSenha()));
        usuario.setDataUltimaAlteracao(new Date());
        usuario.setEndereco(usuarioCriacaoDTO.getEndereco());
        usuario.setAdministrador(usuarioCriacaoDTO.isAdministrador());
        return usuarioRepository.save(usuario);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario atualizarUsuario(Long id, UsuarioAtualizacaoDTO usuarioAtualizacaoDTO) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Usuário não encontrado"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loginAutenticado = authentication != null ? authentication.getName() : null;
        if (loginAutenticado == null || !usuario.getLogin().equals(loginAutenticado)) {
            throw new ResponseStatusException(FORBIDDEN, "Você só pode alterar seus próprios dados");
        }

        usuario.setNome(usuarioAtualizacaoDTO.getNome());
        usuario.setEmail(usuarioAtualizacaoDTO.getEmail());
        usuario.setEndereco(usuarioAtualizacaoDTO.getEndereco());
        usuario.setAdministrador(usuarioAtualizacaoDTO.isAdministrador());
        usuario.setDataUltimaAlteracao(new Date());

        return usuarioRepository.save(usuario);
    }

    public void deletarUsuario(Long id) {
        Usuario usuarioParaDeletar = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Usuário não encontrado"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loginAutenticado = authentication != null ? authentication.getName() : null;
        if (loginAutenticado == null) {
            throw new ResponseStatusException(FORBIDDEN, "Acesso negado");
        }
        Usuario usuarioLogado = usuarioRepository.findByLogin(loginAutenticado)
            .orElseThrow(() -> new ResponseStatusException(FORBIDDEN, "Acesso negado"));

        if (!usuarioLogado.isAdministrador()) {
            throw new ResponseStatusException(FORBIDDEN, "Apenas administradores podem deletar usuários");
        }
        if (usuarioParaDeletar.getLogin().equals(usuarioLogado.getLogin())) {
            throw new ResponseStatusException(FORBIDDEN, "Você não pode deletar o próprio usuário logado");
        }
        usuarioRepository.deleteById(id);
    }

    public String trocarSenha(Long id, TrocaSenhaDTO trocaSenhaDTO) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Usuário não encontrado"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loginAutenticado = authentication != null ? authentication.getName() : null;
        if (loginAutenticado == null || !usuario.getLogin().equals(loginAutenticado)) {
            throw new ResponseStatusException(FORBIDDEN, "Você só pode alterar sua própria senha");
        }
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(trocaSenhaDTO.getSenhaAtual(), usuario.getSenha())) {
            throw new ResponseStatusException(UNAUTHORIZED, "Credenciais inválidas");
        }
        if (!trocaSenhaDTO.getNovaSenha().equals(trocaSenhaDTO.getConfirmacaoSenha())) {
            throw new ResponseStatusException(BAD_REQUEST, "Nova senha e confirmação de senha não coincidem");
        }
        usuario.setSenha(encoder.encode(trocaSenhaDTO.getNovaSenha()));
        usuario.setDataUltimaAlteracao(new Date());
        usuarioRepository.save(usuario);
        return "Senha alterada com sucesso!";
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        return org.springframework.security.core.userdetails.User
                .withUsername(usuario.getLogin())
                .password(usuario.getSenha())
                .authorities("USER")
                .build();
    }

    public Usuario buscarPorLogin(String login) {
        return usuarioRepository.findByLogin(login).orElse(null);
    }

}
