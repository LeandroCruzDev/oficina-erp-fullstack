package com.oficinaparente.erpapi.service;

import com.oficinaparente.erpapi.dto.ItemServicoDTO;
import com.oficinaparente.erpapi.dto.OrdemServicoDTO;
import com.oficinaparente.erpapi.exception.RecursoNaoEncontradoException;
import com.oficinaparente.erpapi.exception.RegraNegocioException;
import com.oficinaparente.erpapi.model.ItemServico;
import com.oficinaparente.erpapi.model.OrdemServico;
import com.oficinaparente.erpapi.model.Veiculo;
import com.oficinaparente.erpapi.repository.OrdemServicoRepository;
import com.oficinaparente.erpapi.repository.VeiculoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class OrdemServicoService {

    private static final Set<String> STATUS_VALIDOS = Set.of("ABERTA", "EM_ANDAMENTO", "CONCLUIDA", "CANCELADA");

    private final OrdemServicoRepository ordemServicoRepository;
    private final VeiculoRepository veiculoRepository;

    public OrdemServicoService(OrdemServicoRepository ordemServicoRepository, VeiculoRepository veiculoRepository) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.veiculoRepository = veiculoRepository;
    }

    @Cacheable(value = "ordens_servico", key = "'todas'")
    public List<OrdemServicoDTO> listarTodas() {
        return ordemServicoRepository.findAll().stream()
                .map(OrdemServicoDTO::fromEntity)
                .toList();
    }

    @Cacheable(value = "ordens_servico", key = "#id")
    public OrdemServicoDTO buscarPorId(Long id) {
        OrdemServico os = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de Serviço não encontrada com ID: " + id));
        return OrdemServicoDTO.fromEntity(os);
    }

    public List<OrdemServicoDTO> listarPorStatus(String status) {
        String statusNormalizado = validarStatus(status);
        return ordemServicoRepository.findByStatusOrderByDataAberturaDesc(statusNormalizado).stream()
                .map(OrdemServicoDTO::fromEntity)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "ordens_servico", allEntries = true)
    public OrdemServicoDTO abrirOrdem(OrdemServicoDTO dto) {
        Veiculo veiculo = veiculoRepository.findById(dto.veiculoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado com ID: " + dto.veiculoId()));

        OrdemServico os = new OrdemServico();
        os.setVeiculo(veiculo);
        os.setDiagnostico(dto.diagnostico());
        os.setStatus(dto.status() != null && !dto.status().isBlank() ? validarStatus(dto.status()) : "ABERTA");

        if (dto.itens() != null && !dto.itens().isEmpty()) {
            os.setItens(converterItens(dto.itens()));
        }

        return OrdemServicoDTO.fromEntity(ordemServicoRepository.save(os));
    }

    @Transactional
    @CacheEvict(value = "ordens_servico", allEntries = true)
    public OrdemServicoDTO atualizarOrdem(Long id, OrdemServicoDTO dto) {
        OrdemServico os = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de Serviço não encontrada com ID: " + id));

        if ("CANCELADA".equals(os.getStatus())) {
            throw new RegraNegocioException("Não é possível editar uma Ordem de Serviço já cancelada.");
        }

        os.setDiagnostico(dto.diagnostico());

        if (dto.status() != null && !dto.status().isBlank()) {
            String novoStatus = validarStatus(dto.status());
            if ("CONCLUIDA".equals(novoStatus) && os.getDataConclusao() == null) {
                os.setDataConclusao(LocalDateTime.now());
            }
            os.setStatus(novoStatus);
        }

        if (dto.itens() != null) {
            os.setItens(converterItens(dto.itens()));
        }

        return OrdemServicoDTO.fromEntity(ordemServicoRepository.save(os));
    }

    @Transactional
    @CacheEvict(value = "ordens_servico", allEntries = true)
    public void excluir(Long id) {
        if (!ordemServicoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Ordem de Serviço não encontrada com ID: " + id);
        }
        ordemServicoRepository.deleteById(id);
    }

    private List<ItemServico> converterItens(List<ItemServicoDTO> itensDto) {
        return itensDto.stream().map(itemDto -> {
            ItemServico item = new ItemServico();
            item.setDescricao(itemDto.descricao());
            item.setTipo(itemDto.tipo() != null && !itemDto.tipo().isBlank() ? itemDto.tipo().toUpperCase() : "SERVICO");
            item.setQuantidade(itemDto.quantidade());
            item.setValorUnitario(itemDto.valorUnitario());
            return item;
        }).toList();
    }

    private String validarStatus(String status) {
        String normalizado = status.toUpperCase().trim();
        if (!STATUS_VALIDOS.contains(normalizado)) {
            throw new RegraNegocioException("Status inválido: " + status + ". Valores aceitos: " + STATUS_VALIDOS);
        }
        return normalizado;
    }
}