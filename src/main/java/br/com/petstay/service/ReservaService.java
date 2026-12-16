package br.com.petstay.service;

import br.com.petstay.dto.ReservaRequest;
import br.com.petstay.dto.ReservaResponse;
import br.com.petstay.exceptions.DefaultExceptionHandler;
import br.com.petstay.model.PetEntity;
import br.com.petstay.model.ReservaEntity;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReservaService {

    private static final int MAXIMO_DIARIAS = 30;
    private static final int DIARIAS_PARA_DESCONTO = 7;
    private static final BigDecimal FATOR_DESCONTO = new BigDecimal("0.90");
    private static final BigDecimal VALOR_BANHO = new BigDecimal("40.00");
    private static final int HORAS_SEM_MULTA = 48;
    private static final LocalTime HORARIO_ENTRADA = LocalTime.of(12, 0);
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private PetService petService;

    public List<ReservaResponse> listar(StatusReserva status) {
        List<ReservaEntity> reservas;
        if (status == null) {
            reservas = reservaRepository.findAll();
        } else {
            reservas = reservaRepository.findByStatus(status);
        }

        List<ReservaResponse> resposta = new ArrayList<>();
        for (ReservaEntity reserva : reservas) {
            resposta.add(converterParaResponse(reserva));
        }
        return resposta;
    }

    public ReservaResponse consultar(Long id) throws DefaultExceptionHandler {
        return converterParaResponse(buscarReserva(id));
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ReservaResponse cadastrar(ReservaRequest request) throws DefaultExceptionHandler {
        PetEntity pet = petService.buscarPet(request.idPet());
        LocalDate dataCadastro = LocalDate.now();
        validarRegras(request, pet, dataCadastro, null);

        ReservaEntity reserva = new ReservaEntity();
        reserva.setDataCadastro(dataCadastro);
        reserva.setStatus(StatusReserva.AGENDADA);
        reserva.setValorMulta(BigDecimal.ZERO.setScale(2));
        preencherDados(reserva, request, pet);
        return converterParaResponse(reservaRepository.save(reserva));
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ReservaResponse editar(Long id, ReservaRequest request) throws DefaultExceptionHandler {
        ReservaEntity reserva = buscarReserva(id);
        if (reserva.getStatus() != StatusReserva.AGENDADA) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(), "Só reservas agendadas podem ser editadas.");
        }

        PetEntity pet = petService.buscarPet(request.idPet());
        validarRegras(request, pet, reserva.getDataCadastro(), id);
        preencherDados(reserva, request, pet);
        return converterParaResponse(reservaRepository.save(reserva));
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ReservaResponse cancelar(Long id) throws DefaultExceptionHandler {
        ReservaEntity reserva = buscarReserva(id);
        if (reserva.getStatus() != StatusReserva.AGENDADA) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(), "Só reservas agendadas podem ser canceladas.");
        }

        reserva.setStatus(StatusReserva.CANCELADA);
        reserva.setValorMulta(calcularMulta(reserva));
        return converterParaResponse(reservaRepository.save(reserva));
    }

    private ReservaEntity buscarReserva(Long id) throws DefaultExceptionHandler {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new DefaultExceptionHandler(HttpStatus.NOT_FOUND.value(), "Reserva não encontrada."));
    }

    private void validarRegras(ReservaRequest request, PetEntity pet, LocalDate dataCadastro, Long idReserva)
            throws DefaultExceptionHandler {
        LocalDate entrada = request.dataEntrada();
        LocalDate saida = request.dataSaida();

        if (!saida.isAfter(entrada)) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "A data de saída deve ser posterior à data de entrada.");
        }

        if (entrada.isBefore(dataCadastro)) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "A entrada não pode ser anterior à data de cadastro da reserva (" + formatar(dataCadastro) + ").");
        }

        long diarias = calcularDiarias(entrada, saida);
        if (diarias > MAXIMO_DIARIAS) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "A estadia pode ter no máximo " + MAXIMO_DIARIAS + " diárias (informado: " + diarias + ").");
        }

        if (pet.getValidadeVacina().isBefore(saida)) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "A vacina do pet " + pet.getNome() + " vence em " + formatar(pet.getValidadeVacina())
                            + ", antes da saída em " + formatar(saida) + ".");
        }

        List<ReservaEntity> sobrepostas = reservaRepository.buscarReservasSobrepostas(pet.getId(), entrada, saida, idReserva);
        if (!sobrepostas.isEmpty()) {
            ReservaEntity conflito = sobrepostas.get(0);
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "O pet " + pet.getNome() + " já possui reserva agendada entre "
                            + formatar(conflito.getDataEntrada()) + " e " + formatar(conflito.getDataSaida()) + ".");
        }
    }

    private void preencherDados(ReservaEntity reserva, ReservaRequest request, PetEntity pet) {
        BigDecimal valorDiaria = pet.getCategoria().getValorDiaria();
        long diarias = calcularDiarias(request.dataEntrada(), request.dataSaida());

        reserva.setPet(pet);
        reserva.setDataEntrada(request.dataEntrada());
        reserva.setDataSaida(request.dataSaida());
        reserva.setIncluiBanho(request.incluiBanho());
        reserva.setValorDiaria(valorDiaria);
        reserva.setValorTotal(calcularValorTotal(valorDiaria, diarias, request.incluiBanho()));
    }

    private long calcularDiarias(LocalDate entrada, LocalDate saida) {
        return ChronoUnit.DAYS.between(entrada, saida);
    }

    private BigDecimal calcularValorTotal(BigDecimal valorDiaria, long diarias, boolean incluiBanho) {
        BigDecimal valorDiarias = valorDiaria.multiply(BigDecimal.valueOf(diarias));

        if (diarias >= DIARIAS_PARA_DESCONTO) {
            valorDiarias = valorDiarias.multiply(FATOR_DESCONTO);
        }

        BigDecimal valorTotal = valorDiarias;
        if (incluiBanho) {
            valorTotal = valorTotal.add(VALOR_BANHO);
        }

        return valorTotal.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularMulta(ReservaEntity reserva) {
        LocalDateTime dataHoraEntrada = reserva.getDataEntrada().atTime(HORARIO_ENTRADA);
        LocalDateTime limiteSemMulta = dataHoraEntrada.minusHours(HORAS_SEM_MULTA);

        if (LocalDateTime.now().isAfter(limiteSemMulta)) {
            return reserva.getValorDiaria();
        }
        return BigDecimal.ZERO.setScale(2);
    }

    private String formatar(LocalDate data) {
        return data.format(FORMATO_DATA);
    }

    private ReservaResponse converterParaResponse(ReservaEntity reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getPet().getId(),
                reserva.getPet().getNome(),
                reserva.getDataCadastro(),
                reserva.getDataEntrada(),
                reserva.getDataSaida(),
                calcularDiarias(reserva.getDataEntrada(), reserva.getDataSaida()),
                reserva.getIncluiBanho(),
                reserva.getValorDiaria(),
                reserva.getValorTotal(),
                reserva.getStatus(),
                reserva.getValorMulta());
    }
}
