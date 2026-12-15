package br.com.petstay.dto;

import br.com.petstay.model.StatusReserva;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservaResponse(
        Long id,
        Long idPet,
        String nomePet,
        @JsonFormat(pattern = "dd/MM/uuuu", lenient = OptBoolean.FALSE)
        LocalDate dataCadastro,
        @JsonFormat(pattern = "dd/MM/uuuu", lenient = OptBoolean.FALSE)
        LocalDate dataEntrada,
        @JsonFormat(pattern = "dd/MM/uuuu", lenient = OptBoolean.FALSE)
        LocalDate dataSaida,
        Long quantidadeDiarias,
        Boolean incluiBanho,
        BigDecimal valorDiaria,
        BigDecimal valorTotal,
        StatusReserva status,
        BigDecimal valorMulta
) {
}
