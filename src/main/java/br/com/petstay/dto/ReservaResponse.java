package br.com.petstay.dto;

import br.com.petstay.model.StatusReserva;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservaResponse(
        Long id,
        Long idPet,
        String nomePet,
        LocalDate dataCadastro,
        LocalDate dataEntrada,
        LocalDate dataSaida,
        Long quantidadeDiarias,
        Boolean incluiBanho,
        BigDecimal valorDiaria,
        BigDecimal valorTotal,
        StatusReserva status,
        BigDecimal valorMulta
) {
}
