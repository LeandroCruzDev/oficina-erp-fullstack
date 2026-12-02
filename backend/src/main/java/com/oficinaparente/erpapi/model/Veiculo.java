package com.oficinaparente.erpapi.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "veiculos", indexes = {@Index(name = "idx_veiculo_placa", columnList = "placa")})
public class Veiculo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Placa é obrigatório")
    @Column(nullable = false, unique = true, length = 10)
    private String placa;

    @NotNull(message = "Marca é obrigatória")
    @Column(nullable = false, length = 60)
    private String marca;

    @NotNull(message = "Modelo é obrigatório")
    @Column(nullable = false, length = 80)
    private String modelo;

    private Integer ano;

    @Column(length = 30)
    private String cor;

    @Column(length = 30)
    private String combustivel;

    @NotNull(message = "Cliente proprietário é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEM;

    @PrePersist
    protected void onCreate(){
        this.criadoEM = LocalDateTime.now();
    }

    public Veiculo() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }

    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    public String getCombustivel() { return combustivel; }
    public void setCombustivel(String combustivel) { this.combustivel = combustivel; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public LocalDateTime getCriadoEM(){return criadoEM;}
}