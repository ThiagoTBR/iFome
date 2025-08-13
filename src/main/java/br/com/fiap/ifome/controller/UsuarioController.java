package br.com.fiap.ifome.controller;

import br.com.fiap.ifome.dto.TrocaSenhaDTO;
import br.com.fiap.ifome.dto.UsuarioAtualizacaoDTO;
import br.com.fiap.ifome.dto.UsuarioCriacaoDTO;
import br.com.fiap.ifome.model.Usuario;
import br.com.fiap.ifome.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<Usuario> criarUsuario(@RequestBody @Valid UsuarioCriacaoDTO usuarioCriacaoDTO) {
        Usuario novoUsuario = usuarioService.criarUsuario(usuarioCriacaoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoUsuario);
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        List<Usuario> usuarios = usuarioService.listarUsuarios();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarUsuarioPorId(@PathVariable Long id) {
        return usuarioService.buscarUsuarioPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> atualizarUsuario(@PathVariable Long id, @RequestBody @Valid UsuarioAtualizacaoDTO usuarioAtualizacaoDTO) {
        Usuario usuarioAtualizado = usuarioService.atualizarUsuario(id, usuarioAtualizacaoDTO);
        return ResponseEntity.ok(usuarioAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarUsuario(@PathVariable Long id) {
        usuarioService.deletarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/troca-senha")
    public ResponseEntity<String> trocarSenha(@PathVariable Long id, @RequestBody @Valid TrocaSenhaDTO trocaSenhaDTO) {
        String mensagem = usuarioService.trocarSenha(id, trocaSenhaDTO);
        return ResponseEntity.ok(mensagem);
    }
}


