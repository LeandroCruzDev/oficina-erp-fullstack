package com.oficinaparente.erpapi.service;

import com.oficinaparente.erpapi.dto.VeiculoDTO;
import com.oficinaparente.erpapi.exception.RecursoNaoEncontradoException;
import com.oficinaparente.erpapi.exception.RegraNegocioException;
import com.oficinaparente.erpapi.model.Cliente;
import com.oficinaparente.erpapi.model.Veiculo;
import com.oficinaparente.erpapi.repository.ClienteRepository;
import com.oficinaparente.erpapi.repository.VeiculoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final ClienteRepository clienteRepository;

    public VeiculoService(VeiculoRepository veiculoRepository, ClienteRepository clienteRepository) {
        this.veiculoRepository = veiculoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Cacheable(value = "veiculos", key = "'todos'")
    public List<VeiculoDTO> listarTodos() {
        return veiculoRepository.findAll().stream()
                .map(VeiculoDTO::fromEntity)
                .toList();
    }

    @Cacheable(value = "veiculos", key = "#id")
    public VeiculoDTO buscarPorId(Long id) {
        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado com ID: " + id));
        return VeiculoDTO.fromEntity(veiculo);
    }

    public VeiculoDTO buscarPorPlaca(String placa) {
        Veiculo veiculo = veiculoRepository.findByPlacaIgnoreCase(placa.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado com placa: " + placa));
        return VeiculoDTO.fromEntity(veiculo);
    }

    public List<VeiculoDTO> listarPorCliente(Long clienteId) {
        return veiculoRepository.findByClienteId(clienteId).stream()
                .map(VeiculoDTO::fromEntity)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "veiculos", allEntries = true)
    public VeiculoDTO criar(VeiculoDTO dto) {
        String placaNormalizada = dto.placa().toUpperCase().trim();
        if (veiculoRepository.existsByPlacaIgnoreCase(placaNormalizada)) {
            throw new RegraNegocioException("Já existe um veículo cadastrado com a placa: " + placaNormalizada);
        }

        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente proprietário não encontrado com ID: " + dto.clienteId()));

        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(placaNormalizada);
        veiculo.setMarca(dto.marca());
        veiculo.setModelo(dto.modelo());
        veiculo.setAno(dto.ano());
        veiculo.setCor(dto.cor());
        veiculo.setCombustivel(dto.combustivel());
        veiculo.setCliente(cliente);

        return VeiculoDTO.fromEntity(veiculoRepository.save(veiculo));
    }

    @Transactional
    @CacheEvict(value = "veiculos", allEntries = true)
    public VeiculoDTO atualizar(Long id, VeiculoDTO dto) {
        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado com ID: " + id));

        String placaNormalizada = dto.placa().toUpperCase().trim();
        veiculoRepository.findByPlacaIgnoreCase(placaNormalizada)
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(v -> {
                    throw new RegraNegocioException("Placa já pertence a outro veículo cadastrado.");
                });

        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente proprietário não encontrado com ID: " + dto.clienteId()));

        veiculo.setPlaca(placaNormalizada);
        veiculo.setMarca(dto.marca());
        veiculo.setModelo(dto.modelo());
        veiculo.setAno(dto.ano());
        veiculo.setCor(dto.cor());
        veiculo.setCombustivel(dto.combustivel());
        veiculo.setCliente(cliente);

        return VeiculoDTO.fromEntity(veiculoRepository.save(veiculo));
    }

    @Transactional
    @CacheEvict(value = "veiculos", allEntries = true)
    public void excluir(Long id) {
        if (!veiculoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Veículo não encontrado com ID: " + id);
        }
        veiculoRepository.deleteById(id);
    }
}
