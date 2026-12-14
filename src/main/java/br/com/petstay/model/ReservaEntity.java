package br.com.petstay.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "TBL_RESERVA")
public class ReservaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_TBL_RESERVA")
    @SequenceGenerator(name = "SEQ_TBL_RESERVA", sequenceName = "SEQ_TBL_RESERVA", allocationSize = 1)
    @Column(name = "SQ_RESERVA")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "SQ_PET", nullable = false)
    private PetEntity pet;

    @Column(name = "DT_CADASTRO", nullable = false)
    private LocalDate dataCadastro;

    @Column(name = "DT_ENTRADA", nullable = false)
    private LocalDate dataEntrada;

    @Column(name = "DT_SAIDA", nullable = false)
    private LocalDate dataSaida;

    @Column(name = "ST_INCLUI_BANHO", nullable = false)
    private Boolean incluiBanho;

    @Enumerated(EnumType.STRING)
    @Column(name = "ST_RESERVA", nullable = false, length = 9)
    private StatusReserva status;

    @Column(name = "VL_DIARIA", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiaria;

    @Column(name = "VL_TOTAL", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "VL_MULTA", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMulta;

    public Long getId() {
        return id;
    }

    public PetEntity getPet() {
        return pet;
    }

    public void setPet(PetEntity pet) {
        this.pet = pet;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDate dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public LocalDate getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(LocalDate dataSaida) {
        this.dataSaida = dataSaida;
    }

    public Boolean getIncluiBanho() {
        return incluiBanho;
    }

    public void setIncluiBanho(Boolean incluiBanho) {
        this.incluiBanho = incluiBanho;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setStatus(StatusReserva status) {
        this.status = status;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(BigDecimal valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public BigDecimal getValorMulta() {
        return valorMulta;
    }

    public void setValorMulta(BigDecimal valorMulta) {
        this.valorMulta = valorMulta;
    }
}
