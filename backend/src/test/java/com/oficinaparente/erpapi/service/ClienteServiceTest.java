package com.oficinaparente.erpapi.service;

import com.oficinaparente.erpapi.dto.ClienteDTO;
import com.oficinaparente.erpapi.exception.RecursoNaoEncontradoException;
import com.oficinaparente.erpapi.exception.RegraNegocioException;
import com.oficinaparente.erpapi.model.Cliente;
import com.oficinaparente.erpapi.repository.ClienteRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;


    @Test
    @DisplayName("Deve cadastrar um cliente com sucesso quando CPF/CNPJ for único")
    void deveCriarClienteComSucesso() {
        // Given
        ClienteDTO entrada = new ClienteDTO(null, "Carlos Alberto", "12999998888", "123.456.789-00", "carlos@email.com", null);
        Cliente salvo = new Cliente();
        salvo.setId(1L);
        salvo.setNome(entrada.nome());
        salvo.setTelefone(entrada.telefone());
        salvo.setCpfCnpj(entrada.cpfCnpj());
        salvo.setEmail(entrada.email());

        when(clienteRepository.existsByCpfCnpj("123.456.789-00")).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenReturn(salvo);

        // When
        ClienteDTO resultado = clienteService.criar(entrada);

        // Then
        assertNotNull(resultado);
        assertEquals(1L, resultado.id());
        assertEquals("Carlos Alberto", resultado.nome());
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }


    @Test
    @DisplayName("Deve lançar RegraNegocioException ao tentar cadastrar CPF/CNPJ já existente")
    void deveLancarExcecaoQuandoCpfCnpjDuplicado() {
        // Given
        ClienteDTO entrada = new ClienteDTO(null, "João Silva", "12988887777", "123.456.789-00", "joao@email.com", null);
        when(clienteRepository.existsByCpfCnpj("123.456.789-00")).thenReturn(true);

        // When & Then
        RegraNegocioException ex = assertThrows(RegraNegocioException.class, () -> clienteService.criar(entrada));
        assertTrue(ex.getMessage().contains("123.456.789-00"));
        verify(clienteRepository, never()).save(any());
    }


    @Test
    @DisplayName("Deve lançar RecursoNaoEncontradoException ao buscar ID inexistente")
    void deveLancarExcecaoQuandoClienteNaoEncontrado() {
        // Given
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RecursoNaoEncontradoException.class, () -> clienteService.buscarPorId(99L));
    }

}
