package br.com.petstay.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "TBL_PET")
public class PetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_TBL_PET")
    @SequenceGenerator(name = "SEQ_TBL_PET", sequenceName = "SEQ_TBL_PET", allocationSize = 1)
    @Column(name = "SQ_PET")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "SQ_CATEGORIA_PET", nullable = false)
    private CategoriaPetEntity categoria;

    @Column(name = "TX_NOME", nullable = false, length = 100)
    private String nome;

    @Column(name = "DT_NASCIMENTO", nullable = false)
    private LocalDate dataNascimento;

    @Column(name = "DT_VALIDADE_VACINA", nullable = false)
    private LocalDate validadeVacina;

    @Column(name = "TX_NOME_TUTOR", nullable = false, length = 100)
    private String nomeTutor;

    @Column(name = "TX_TELEFONE_TUTOR", nullable = false, length = 20)
    private String telefoneTutor;

    public Long getId() {
        return id;
    }

    public CategoriaPetEntity getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaPetEntity categoria) {
        this.categoria = categoria;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public LocalDate getValidadeVacina() {
        return validadeVacina;
    }

    public void setValidadeVacina(LocalDate validadeVacina) {
        this.validadeVacina = validadeVacina;
    }

    public String getNomeTutor() {
        return nomeTutor;
    }

    public void setNomeTutor(String nomeTutor) {
        this.nomeTutor = nomeTutor;
    }

    public String getTelefoneTutor() {
        return telefoneTutor;
    }

    public void setTelefoneTutor(String telefoneTutor) {
        this.telefoneTutor = telefoneTutor;
    }
}
