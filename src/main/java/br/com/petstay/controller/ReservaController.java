package br.com.petstay.controller;

import br.com.petstay.dto.ReservaRequest;
import br.com.petstay.dto.ReservaResponse;
import br.com.petstay.exceptions.DefaultExceptionHandler;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @GetMapping
    public ResponseEntity<List<ReservaResponse>> listar(@RequestParam(required = false) StatusReserva status) {
        return ResponseEntity.ok(reservaService.listar(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> consultar(@PathVariable Long id) throws DefaultExceptionHandler {
        return ResponseEntity.ok(reservaService.consultar(id));
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> cadastrar(@Valid @RequestBody ReservaRequest request)
            throws DefaultExceptionHandler {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.cadastrar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservaResponse> editar(@PathVariable Long id, @Valid @RequestBody ReservaRequest request)
            throws DefaultExceptionHandler {
        return ResponseEntity.ok(reservaService.editar(id, request));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ReservaResponse> cancelar(@PathVariable Long id) throws DefaultExceptionHandler {
        return ResponseEntity.ok(reservaService.cancelar(id));
    }
}
