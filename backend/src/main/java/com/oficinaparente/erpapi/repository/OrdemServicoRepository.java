package com.oficinaparente.erpapi.repository;

import com.oficinaparente.erpapi.model.OrdemServico;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    @Override
    @EntityGraph(attributePaths = {"veiculo","veiculo.cliente","itens"})
    List<OrdemServico> findAll();

    @Override
    @EntityGraph(attributePaths = {"veiculo", "veiculo.cliente", "itens"})
    Optional<OrdemServico> findById(Long id);

    @EntityGraph(attributePaths = {"veiculo", "veiculo.cliente", "itens"})
    List<OrdemServico> findByStatusOrderByDataAberturaDesc(String status);

    @EntityGraph(attributePaths = {"veiculo", "veiculo.cliente", "itens"})
    List<OrdemServico> findByVeiculoIdOrderByDataAberturaDesc(Long veiculoId);


}
