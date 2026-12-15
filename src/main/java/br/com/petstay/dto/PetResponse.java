package br.com.petstay.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;

import java.time.LocalDate;

public record PetResponse(
        Long id,
        String nome,
        String especie,
        String porte,
        @JsonFormat(pattern = "dd/MM/uuuu", lenient = OptBoolean.FALSE)
        LocalDate dataNascimento,
        @JsonFormat(pattern = "dd/MM/uuuu", lenient = OptBoolean.FALSE)
        LocalDate validadeVacina,
        String nomeTutor,
        String telefoneTutor
) {
}
