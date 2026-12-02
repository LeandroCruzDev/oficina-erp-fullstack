package com.oficinaparente.erpapi.dto;

import com.oficinaparente.erpapi.model.ItemServico;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.io.Serializable;
import java.math.BigDecimal;

public record ItemServicoDTO(Long id,
                             @NotBlank(message = "Descrição do item é obrigatória") String descricao,
                             String tipo,
                             @NotNull(message = "Quantidade é obrigatória")
                             @Positive(message = "Quantidade deve ser maior que zero") Integer quantidade,
                             @NotNull(message = "Valor unitário é obrigatório") BigDecimal valorUnitario,
                             BigDecimal subtotal) implements Serializable {

    public static ItemServicoDTO fromEntity(ItemServico item) {
        return new ItemServicoDTO(
                item.getId(),
                item.getDescricao(),
                item.getTipo(),
                item.getQuantidade(),
                item.getValorUnitario(),
                item.getSubtotal()
        );
    }

}
