package br.com.petstay.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReservaRequest(

        @NotNull(message = "O pet é obrigatório.")
        Long idPet,

        @NotNull(message = "A data de entrada é obrigatória.")
        @JsonFormat(pattern = "dd/MM/uuuu", lenient = OptBoolean.FALSE)
        LocalDate dataEntrada,

        @NotNull(message = "A data de saída é obrigatória.")
        @JsonFormat(pattern = "dd/MM/uuuu", lenient = OptBoolean.FALSE)
        LocalDate dataSaida,

        @NotNull(message = "Informe se a reserva inclui banho.")
        Boolean incluiBanho
) {
}
