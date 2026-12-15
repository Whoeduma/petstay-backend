package br.com.petstay.controller;

import br.com.petstay.dto.PetRequest;
import br.com.petstay.dto.PetResponse;
import br.com.petstay.exceptions.DefaultExceptionHandler;
import br.com.petstay.service.PetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    @Autowired
    private PetService petService;

    @GetMapping
    public ResponseEntity<List<PetResponse>> listar() {
        return ResponseEntity.ok(petService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetResponse> consultar(@PathVariable Long id) throws DefaultExceptionHandler {
        return ResponseEntity.ok(petService.consultar(id));
    }

    @PostMapping
    public ResponseEntity<PetResponse> cadastrar(@Valid @RequestBody PetRequest request) throws DefaultExceptionHandler {
        return ResponseEntity.status(HttpStatus.CREATED).body(petService.cadastrar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetResponse> editar(@PathVariable Long id, @Valid @RequestBody PetRequest request)
            throws DefaultExceptionHandler {
        return ResponseEntity.ok(petService.editar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) throws DefaultExceptionHandler {
        petService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
