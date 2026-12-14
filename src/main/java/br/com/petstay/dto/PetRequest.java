package br.com.petstay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PetRequest(

        @NotBlank(message = "O nome do pet é obrigatório.")
        @Size(max = 100, message = "O nome do pet deve ter no máximo 100 caracteres.")
        String nome,

        @NotBlank(message = "A espécie é obrigatória.")
        String especie,

        String porte,

        @NotNull(message = "A data de nascimento é obrigatória.")
        LocalDate dataNascimento,

        @NotNull(message = "A validade da vacina é obrigatória.")
        LocalDate validadeVacina,

        @NotBlank(message = "O nome do tutor é obrigatório.")
        @Size(max = 100, message = "O nome do tutor deve ter no máximo 100 caracteres.")
        String nomeTutor,

        @NotBlank(message = "O telefone do tutor é obrigatório.")
        @Size(max = 20, message = "O telefone do tutor deve ter no máximo 20 caracteres.")
        String telefoneTutor
) {
}
