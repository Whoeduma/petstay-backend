package br.com.petstay.service;

import br.com.petstay.dto.PetRequest;
import br.com.petstay.dto.PetResponse;
import br.com.petstay.exceptions.DefaultExceptionHandler;
import br.com.petstay.model.CategoriaPetEntity;
import br.com.petstay.model.PetEntity;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.repository.CategoriaPetRepository;
import br.com.petstay.repository.PetRepository;
import br.com.petstay.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PetService {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private CategoriaPetRepository categoriaPetRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    public List<PetResponse> listar() {
        List<PetResponse> pets = new ArrayList<>();
        for (PetEntity pet : petRepository.findAll()) {
            pets.add(converterParaResponse(pet));
        }
        return pets;
    }

    public PetResponse consultar(Long id) throws DefaultExceptionHandler {
        return converterParaResponse(buscarPet(id));
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public PetResponse cadastrar(PetRequest request) throws DefaultExceptionHandler {
        PetEntity pet = new PetEntity();
        preencherDados(pet, request);
        return converterParaResponse(petRepository.save(pet));
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public PetResponse editar(Long id, PetRequest request) throws DefaultExceptionHandler {
        PetEntity pet = buscarPet(id);
        preencherDados(pet, request);
        return converterParaResponse(petRepository.save(pet));
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void excluir(Long id) throws DefaultExceptionHandler {
        PetEntity pet = buscarPet(id);
        if (reservaRepository.existsByPetIdAndStatus(id, StatusReserva.AGENDADA)) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "O pet " + pet.getNome() + " possui reserva agendada e não pode ser excluído.");
        }
        reservaRepository.deleteByPetId(id);
        petRepository.delete(pet);
    }

    public PetEntity buscarPet(Long id) throws DefaultExceptionHandler {
        return petRepository.findById(id)
                .orElseThrow(() -> new DefaultExceptionHandler(HttpStatus.NOT_FOUND.value(), "Pet não encontrado."));
    }

    private void preencherDados(PetEntity pet, PetRequest request) throws DefaultExceptionHandler {
        pet.setCategoria(buscarCategoria(request.especie(), request.porte()));
        pet.setNome(request.nome());
        pet.setDataNascimento(request.dataNascimento());
        pet.setValidadeVacina(request.validadeVacina());
        pet.setNomeTutor(request.nomeTutor());
        pet.setTelefoneTutor(request.telefoneTutor());
    }

    private CategoriaPetEntity buscarCategoria(String especie, String porte) throws DefaultExceptionHandler {
        return categoriaPetRepository.findByEspecieAndPorte(especie, porte)
                .orElseThrow(() -> new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                        "Espécie ou porte inválido. Informe CAO com porte P, M ou G, ou GATO sem porte."));
    }

    private PetResponse converterParaResponse(PetEntity pet) {
        return new PetResponse(
                pet.getId(),
                pet.getNome(),
                pet.getCategoria().getEspecie(),
                pet.getCategoria().getPorte(),
                pet.getDataNascimento(),
                pet.getValidadeVacina(),
                pet.getNomeTutor(),
                pet.getTelefoneTutor());
    }
}
