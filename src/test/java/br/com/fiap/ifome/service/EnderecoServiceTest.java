package br.com.fiap.ifome.service;

import br.com.fiap.ifome.model.Endereco;
import br.com.fiap.ifome.repository.EnderecoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnderecoServiceTest {

    @Mock
    private EnderecoRepository enderecoRepository;

    @InjectMocks
    private EnderecoService enderecoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void criarEndereco_DeveSalvarEndereco() {
        Endereco endereco = new Endereco();
        when(enderecoRepository.save(endereco)).thenReturn(endereco);
        Endereco result = enderecoService.criarEndereco(endereco);
        assertEquals(endereco, result);
        verify(enderecoRepository, times(1)).save(endereco);
    }

    @Test
    void listarEnderecos_DeveRetornarLista() {
        List<Endereco> lista = Arrays.asList(new Endereco(), new Endereco());
        when(enderecoRepository.findAll()).thenReturn(lista);
        List<Endereco> result = enderecoService.listarEnderecos();
        assertEquals(2, result.size());
        verify(enderecoRepository, times(1)).findAll();
    }

    @Test
    void buscarEnderecoPorId_DeveRetornarOptional() {
        Endereco endereco = new Endereco();
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(endereco));
        Optional<Endereco> result = enderecoService.buscarEnderecoPorId(1L);
        assertTrue(result.isPresent());
        assertEquals(endereco, result.get());
        verify(enderecoRepository, times(1)).findById(1L);
    }

    @Test
    void atualizarEndereco_DeveSalvarEndereco() {
        Endereco endereco = new Endereco();
        when(enderecoRepository.save(endereco)).thenReturn(endereco);
        Endereco result = enderecoService.atualizarEndereco(endereco);
        assertEquals(endereco, result);
        verify(enderecoRepository, times(1)).save(endereco);
    }

    @Test
    void deletarEndereco_DeveChamarDeleteById() {
        doNothing().when(enderecoRepository).deleteById(1L);
        enderecoService.deletarEndereco(1L);
        verify(enderecoRepository, times(1)).deleteById(1L);
    }
}

