package com.oficinaparente.erpapi.controller;

import com.oficinaparente.erpapi.dto.ClienteDTO;
import com.oficinaparente.erpapi.exception.RecursoNaoEncontradoException;
import com.oficinaparente.erpapi.service.ClienteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    @MockitoBean
    private CacheManager cacheManager;

    @Test
    @DisplayName("POST /api/v1/clientes deve retornar 201 Created e header Location quando payload for válido")
    void deveRetornar201CreatedQuandoPayloadValido() throws Exception {
        ClienteDTO resposta = new ClienteDTO(
                1L, "Carlos Alberto", "12999998888", "123.456.789-00", "carlos@email.com", LocalDateTime.now()
        );
        when(clienteService.criar(any(ClienteDTO.class))).thenReturn(resposta);

        String jsonEntrada = """
                {
                  "nome": "Carlos Alberto",
                  "telefone": "12999998888",
                  "cpfCnpj": "123.456.789-00",
                  "email": "carlos@email.com"
                }
                """;

        mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonEntrada))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/clientes/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Carlos Alberto"));
    }

    @Test
    @DisplayName("POST /api/v1/clientes deve retornar 400 Bad Request (RFC 7807) quando campos obrigatórios falharem")
    void deveRetornar400QuandoCamposInvalidos() throws Exception {
        String jsonInvalido = """
                {
                  "nome": "",
                  "telefone": "",
                  "email": "email-invalido"
                }
                """;

        mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.email").exists());
    }

    @Test
    @DisplayName("GET /api/v1/clientes/{id} deve retornar 404 Not Found (RFC 7807) quando ID não existir")
    void deveRetornar404QuandoClienteNaoExistir() throws Exception {
        when(clienteService.buscarPorId(99L))
                .thenThrow(new RecursoNaoEncontradoException("Cliente não encontrado com ID: 99"));

        mockMvc.perform(get("/api/v1/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("Cliente não encontrado com ID: 99"));
    }
}