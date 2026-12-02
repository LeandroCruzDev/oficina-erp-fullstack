package com.oficinaparente.erpapi.dto;

import com.oficinaparente.erpapi.model.Veiculo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public record VeiculoDTO(Long id,
                         @NotBlank(message = "Placa é obrigatória") String placa,
                         @NotBlank(message = "Marca é obrigatória") String marca,
                         @NotBlank(message = "Modelo é obrigatório") String modelo,
                         Integer ano,
                         String cor,
                         String combustivel,
                         @NotNull(message = "ID do cliente é obrigatório") Long clienteId,
                         String clienteNome) implements Serializable {

    public static VeiculoDTO fromEntity(Veiculo veiculo) {
        return new VeiculoDTO(
                veiculo.getId(),
                veiculo.getPlaca(),
                veiculo.getMarca(),
                veiculo.getModelo(),
                veiculo.getAno(),
                veiculo.getCor(),
                veiculo.getCombustivel(),
                veiculo.getCliente().getId(),
                veiculo.getCliente().getNome()
        );
    }
}
