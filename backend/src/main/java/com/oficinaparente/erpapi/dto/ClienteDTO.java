package com.oficinaparente.erpapi.dto;

import com.oficinaparente.erpapi.model.Cliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;
import java.time.LocalDateTime;

public record ClienteDTO(Long id,
                         @NotBlank(message = "Nome do cliente é obrigatório") String nome,
                         @NotBlank(message = "Telefone é obrigatório") String telefone,
                         String cpfCnpj,
                         @Email(message = "E-mail inválido") String email,
                         LocalDateTime criadoEm) implements Serializable {

    public static ClienteDTO fromEntity(Cliente cliente){
        return new ClienteDTO(cliente.getId(), cliente.getNome(), cliente.getTelefone(), cliente.getCpfCnpj(), cliente.getEmail(), cliente.getCriadoEm());
    }

}
