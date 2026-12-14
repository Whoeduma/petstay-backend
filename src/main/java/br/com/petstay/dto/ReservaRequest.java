package br.com.petstay.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReservaRequest(

        @NotNull(message = "O pet é obrigatório.")
        Long idPet,

        @NotNull(message = "A data de entrada é obrigatória.")
        LocalDate dataEntrada,

        @NotNull(message = "A data de saída é obrigatória.")
        LocalDate dataSaida,

        @NotNull(message = "Informe se a reserva inclui banho.")
        Boolean incluiBanho
) {
}
