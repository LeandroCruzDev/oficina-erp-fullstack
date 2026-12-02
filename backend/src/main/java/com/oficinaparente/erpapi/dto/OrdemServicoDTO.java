package com.oficinaparente.erpapi.dto;

import com.oficinaparente.erpapi.model.OrdemServico;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdemServicoDTO(Long id,
                              String status,
                              LocalDateTime dataAbertura,
                              LocalDateTime dataConclusao,
                              String diagnostico,
                              BigDecimal valorTotal,
                              @NotNull(message = "ID do veículo é obrigatório") Long veiculoId,
                              String veiculoPlaca,
                              String veiculoModelo,
                              String clienteNome,
                              @Valid List<ItemServicoDTO> itens) implements Serializable {


    public static OrdemServicoDTO fromEntity(OrdemServico os) {
        List<ItemServicoDTO> itensDto = os.getItens() != null
                ? os.getItens().stream().map(ItemServicoDTO::fromEntity).toList()
                : List.of();

        return new OrdemServicoDTO(
                os.getId(),
                os.getStatus(),
                os.getDataAbertura(),
                os.getDataConclusao(),
                os.getDiagnostico(),
                os.getValorTotal(),
                os.getVeiculo().getId(),
                os.getVeiculo().getPlaca(),
                os.getVeiculo().getMarca() + " " + os.getVeiculo().getModelo(),
                os.getVeiculo().getCliente().getNome(),
                itensDto
        );
    }

}
