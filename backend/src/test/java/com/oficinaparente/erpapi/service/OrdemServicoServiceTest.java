package com.oficinaparente.erpapi.service;


import com.oficinaparente.erpapi.dto.ItemServicoDTO;
import com.oficinaparente.erpapi.dto.OrdemServicoDTO;
import com.oficinaparente.erpapi.exception.RegraNegocioException;
import com.oficinaparente.erpapi.model.Cliente;
import com.oficinaparente.erpapi.model.OrdemServico;
import com.oficinaparente.erpapi.model.Veiculo;
import com.oficinaparente.erpapi.repository.OrdemServicoRepository;
import com.oficinaparente.erpapi.repository.VeiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrdemServicoServiceTest {


    @Mock
    private OrdemServicoRepository ordemServicoRepository;

    @Mock
    private VeiculoRepository veiculoRepository;

    @InjectMocks
    private OrdemServicoService ordemServicoService;

    private Veiculo veiculoPadrao;

    @BeforeEach
    void setUp() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("Carlos Alberto");

        veiculoPadrao = new Veiculo();
        veiculoPadrao.setId(1L);
        veiculoPadrao.setPlaca("ABC1D23");
        veiculoPadrao.setMarca("Fiat");
        veiculoPadrao.setModelo("Uno Mille");
        veiculoPadrao.setCliente(cliente);
    }


    @Test
    @DisplayName("Deve abrir Ordem de Serviço calculando o valor total dos itens corretamente")
    void deveAbrirOrdemCalculandoValorTotal() {
        // Given
        List<ItemServicoDTO> itens = List.of(
                new ItemServicoDTO(null, "Kit reparo carburador", "PECA", 1, new BigDecimal("145.50"), null),
                new ItemServicoDTO(null, "Mão de obra regulagem", "SERVICO", 2, new BigDecimal("90.00"), null)
        );
        OrdemServicoDTO entrada = new OrdemServicoDTO(
                null, null, null, null, "Revisão carburador", null,
                1L, null, null, null, itens
        );

        when(veiculoRepository.findById(1L)).thenReturn(Optional.of(veiculoPadrao));
        when(ordemServicoRepository.save(any(OrdemServico.class))).thenAnswer(invocation -> {
            OrdemServico os = invocation.getArgument(0);
            os.setId(10L);
            return os;
        });

        // When
        OrdemServicoDTO resultado = ordemServicoService.abrirOrdem(entrada);

        // Then
        assertEquals(10L, resultado.id());
        assertEquals("ABERTA", resultado.status());
        assertEquals(new BigDecimal("325.50"), resultado.valorTotal());
        assertEquals(2, resultado.itens().size());
    }



    @Test
    @DisplayName("Deve registrar data de conclusão ao mudar status da OS para CONCLUIDA")
    void deveRegistrarDataConclusaoAoFinalizarOrdem() {
        // Given
        OrdemServico osExistente = new OrdemServico();
        osExistente.setId(10L);
        osExistente.setStatus("EM_ANDAMENTO");
        osExistente.setVeiculo(veiculoPadrao);

        OrdemServicoDTO atualizacao = new OrdemServicoDTO(
                10L, "CONCLUIDA", null, null, "Serviço finalizado e testado", null,
                1L, null, null, null, null
        );

        when(ordemServicoRepository.findById(10L)).thenReturn(Optional.of(osExistente));
        when(ordemServicoRepository.save(any(OrdemServico.class))).thenAnswer(i -> i.getArgument(0));

        // When
        OrdemServicoDTO resultado = ordemServicoService.atualizarOrdem(10L, atualizacao);

        // Then
        assertEquals("CONCLUIDA", resultado.status());
        assertNotNull(resultado.dataConclusao());
    }



    @Test
    @DisplayName("Deve impedir edição de Ordem de Serviço já cancelada")
    void deveImpedirEdicaoDeOrdemCancelada() {
        // Given
        OrdemServico osCancelada = new OrdemServico();
        osCancelada.setId(10L);
        osCancelada.setStatus("CANCELADA");
        osCancelada.setVeiculo(veiculoPadrao);

        OrdemServicoDTO tentativaEdicao = new OrdemServicoDTO(
                10L, "ABERTA", null, null, "Tentativa reabertura", null,
                1L, null, null, null, null
        );

        when(ordemServicoRepository.findById(10L)).thenReturn(Optional.of(osCancelada));

        // When & Then
        assertThrows(RegraNegocioException.class, () -> ordemServicoService.atualizarOrdem(10L, tentativaEdicao));
        verify(ordemServicoRepository, never()).save(any());
    }





}
