package br.com.petstay.repository;

import br.com.petstay.model.CategoriaPetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaPetRepository extends JpaRepository<CategoriaPetEntity, Long> {

    Optional<CategoriaPetEntity> findByEspecieAndPorte(String especie, String porte);
}
