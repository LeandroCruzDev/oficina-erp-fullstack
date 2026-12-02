package com.oficinaparente.erpapi.service;


import com.oficinaparente.erpapi.dto.ClienteDTO;
import com.oficinaparente.erpapi.exception.RecursoNaoEncontradoException;
import com.oficinaparente.erpapi.exception.RegraNegocioException;
import com.oficinaparente.erpapi.model.Cliente;
import com.oficinaparente.erpapi.repository.ClienteRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Cacheable(value = "clientes", key = "'todos'")
    public List<ClienteDTO> listarTodos(){
        return clienteRepository.findAllByOrderByNomeAsc().stream().map(ClienteDTO::fromEntity).toList();
    }

    @Cacheable(value = "clientes", key = "#id")
    public ClienteDTO buscarPorId(Long id){
        Cliente cliente = clienteRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado com Id"+ id));
        return ClienteDTO.fromEntity(cliente);
    }

    public List<ClienteDTO> buscarPorNome(String nome) {
        return clienteRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome).stream()
                .map(ClienteDTO::fromEntity)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "clientes", allEntries = true)
    public ClienteDTO criar(ClienteDTO dto) {
        if (dto.cpfCnpj() != null && !dto.cpfCnpj().isBlank() && clienteRepository.existsByCpfCnpj(dto.cpfCnpj())) {
            throw new RegraNegocioException("Já existe um cliente cadastrado com o CPF/CNPJ: " + dto.cpfCnpj());
        }

        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome());
        cliente.setTelefone(dto.telefone());
        cliente.setCpfCnpj(dto.cpfCnpj());
        cliente.setEmail(dto.email());

        return ClienteDTO.fromEntity(clienteRepository.save(cliente));
    }


    @Transactional
    @CacheEvict(value = "clientes", allEntries = true)
    public ClienteDTO atualizar(Long id, ClienteDTO dto) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado com ID: " + id));

        if (dto.cpfCnpj() != null && !dto.cpfCnpj().isBlank()) {
            clienteRepository.findByCpfCnpj(dto.cpfCnpj())
                    .filter(existente -> !existente.getId().equals(id))
                    .ifPresent(c -> {
                        throw new RegraNegocioException("CPF/CNPJ já utilizado por outro cliente.");
                    });
        }

        cliente.setNome(dto.nome());
        cliente.setTelefone(dto.telefone());
        cliente.setCpfCnpj(dto.cpfCnpj());
        cliente.setEmail(dto.email());

        return ClienteDTO.fromEntity(clienteRepository.save(cliente));
    }


    @Transactional
    @CacheEvict(value = "clientes", allEntries = true)
    public void excluir(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Cliente não encontrado com ID: " + id);
        }
        clienteRepository.deleteById(id);
    }

}
