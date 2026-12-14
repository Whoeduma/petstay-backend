package br.com.petstay.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "TBL_CATEGORIA_PET")
public class CategoriaPetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_TBL_CATEGORIA_PET")
    @SequenceGenerator(name = "SEQ_TBL_CATEGORIA_PET", sequenceName = "SEQ_TBL_CATEGORIA_PET", allocationSize = 1)
    @Column(name = "SQ_CATEGORIA_PET")
    private Long id;

    @Column(name = "TX_ESPECIE", nullable = false, length = 4)
    private String especie;

    @Column(name = "TX_PORTE", length = 1)
    private String porte;

    @Column(name = "VL_DIARIA", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiaria;

    public Long getId() {
        return id;
    }

    public String getEspecie() {
        return especie;
    }

    public String getPorte() {
        return porte;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }
}
