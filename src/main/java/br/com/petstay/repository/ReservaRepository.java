package br.com.petstay.repository;

import br.com.petstay.model.ReservaEntity;
import br.com.petstay.model.StatusReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservaRepository extends JpaRepository<ReservaEntity, Long> {

    List<ReservaEntity> findByStatus(StatusReserva status);

    boolean existsByPetIdAndStatus(Long idPet, StatusReserva status);

    void deleteByPetId(Long idPet);

    @Query("""
            SELECT r FROM ReservaEntity r
            WHERE r.pet.id = :idPet
              AND r.status = br.com.petstay.model.StatusReserva.AGENDADA
              AND r.dataEntrada < :dataSaida
              AND r.dataSaida > :dataEntrada
              AND (:idReserva IS NULL OR r.id <> :idReserva)
            """)
    List<ReservaEntity> buscarReservasSobrepostas(@Param("idPet") Long idPet,
                                                  @Param("dataEntrada") LocalDate dataEntrada,
                                                  @Param("dataSaida") LocalDate dataSaida,
                                                  @Param("idReserva") Long idReserva);
}
