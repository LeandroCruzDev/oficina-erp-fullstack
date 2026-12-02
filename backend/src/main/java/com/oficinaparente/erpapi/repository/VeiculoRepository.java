package com.oficinaparente.erpapi.repository;

import com.oficinaparente.erpapi.model.Veiculo;
import jakarta.persistence.Entity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    @EntityGraph(attributePaths = {"cliente"})
    Optional<Veiculo> findByPlacaIgnoreCase(String placa);

    boolean existsByPlacaIgnoreCase(String placa);

    @EntityGraph(attributePaths = {"cliente"})
    List<Veiculo> findByClienteId(Long clienteId);

    @Override
    @EntityGraph(attributePaths = {"cliente"})
    List<Veiculo> findAll();

    @Override
    @EntityGraph(attributePaths = {"cliente"})
    Optional<Veiculo> findById(Long id);
}
