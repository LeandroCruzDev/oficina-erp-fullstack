package com.oficinaparente.erpapi.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordens_servico", indexes = {@Index(name = "idx_os_status", columnList = "status"),
        @Index(name = "idx_os_data_abertura", columnList = "data_abertura")})
public class OrdemServico implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 25)
    private String status = "ABERTA";

    @Column(name = "data_abertura", nullable = false, updatable = false)
    private LocalDateTime dataAbertura = LocalDateTime.now();

    @Column(name = "data_conclusao")
    private LocalDateTime dataConclusao;

    @Column(columnDefinition = "TEXT")
    private String diagnostico;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    @NotNull(message = "Veículo é obrigatório na ordem de serviço")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ItemServico> itens = new ArrayList<>();

    @PrePersist
    protected void onCreate(){
        this.dataAbertura = LocalDateTime.now();
        recalcularTotal();
    }

    @PreUpdate
    protected void OnUpdate(){
        recalcularTotal();
    }

    public OrdemServico() {}

    public void recalcularTotal() {

        if(this.itens == null || this.itens.isEmpty()){
            this.valorTotal = BigDecimal.ZERO;
            return;
        }
        this.valorTotal = itens.stream()
                .map(ItemServico::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public void setDataAbertura(LocalDateTime dataAbertura) { this.dataAbertura = dataAbertura; }

    public LocalDateTime getDataConclusao() { return dataConclusao; }
    public void setDataConclusao(LocalDateTime dataConclusao) { this.dataConclusao = dataConclusao; }

    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }

    public BigDecimal getValorTotal() { return valorTotal; }

    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }

    public List<ItemServico> getItens() { return itens; }
    public void setItens(List<ItemServico> itens) {
        this.itens = itens;
        if (itens != null) {
            itens.forEach(item -> item.setOrdemServico(this));
            recalcularTotal();
        }
    }
}