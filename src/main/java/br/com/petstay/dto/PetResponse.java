package br.com.petstay.dto;

import java.time.LocalDate;

public record PetResponse(
        Long id,
        String nome,
        String especie,
        String porte,
        LocalDate dataNascimento,
        LocalDate validadeVacina,
        String nomeTutor,
        String telefoneTutor
) {
}
