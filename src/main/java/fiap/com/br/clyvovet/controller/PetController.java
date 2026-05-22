package fiap.com.br.clyvovet.controller;

import fiap.com.br.clyvovet.dto.PetDTO;
import fiap.com.br.clyvovet.model.Pet;
import fiap.com.br.clyvovet.model.Tutor;
import fiap.com.br.clyvovet.repository.PetRepository;
import fiap.com.br.clyvovet.repository.TutorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/pets")
@RequiredArgsConstructor
@Tag(name = "Pets", description = "Gerenciamento de pets")
public class PetController {

    private final PetRepository petRepository;
    private final TutorRepository tutorRepository;

    @GetMapping
    @Operation(summary = "Lista todos os pets com paginação")
    public Page<PetDTO> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return petRepository.findAll(PageRequest.of(page, size)).map(PetDTO::fromEntity);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca pet por ID")
    public ResponseEntity<PetDTO> buscarPorId(@PathVariable Long id) {
        return petRepository.findById(id)
                .map(p -> ResponseEntity.ok(PetDTO.fromEntity(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/tutor/{tutorId}")
    @Operation(summary = "Lista pets de um tutor")
    public List<PetDTO> buscarPorTutor(@PathVariable Long tutorId) {
        return petRepository.findByTutorId(tutorId)
                .stream().map(PetDTO::fromEntity).toList();
    }

    @GetMapping("/especie")
    @Operation(summary = "Lista pets por espécie com paginação")
    public Page<PetDTO> buscarPorEspecie(
            @RequestParam String especie,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return petRepository.findByEspecieIgnoreCase(especie, PageRequest.of(page, size))
                .map(PetDTO::fromEntity);
    }

    @PostMapping
    @Operation(summary = "Cadastra um novo pet")
    public ResponseEntity<?> criar(@Valid @RequestBody PetDTO dto) {
        return tutorRepository.findById(dto.getTutorId()).map(tutor -> {
            Pet pet = petRepository.save(dto.toEntity(tutor));
            return ResponseEntity.status(201).body(PetDTO.fromEntity(pet));
        }).orElse(ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza dados de um pet")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @Valid @RequestBody PetDTO dto) {
        return petRepository.findById(id).map(pet ->
                tutorRepository.findById(dto.getTutorId()).map(tutor -> {
                    pet.setNome(dto.getNome()); pet.setEspecie(dto.getEspecie());
                    pet.setRaca(dto.getRaca()); pet.setDataNascimento(dto.getDataNascimento());
                    pet.setPeso(dto.getPeso()); pet.setTutor(tutor);
                    return ResponseEntity.ok(PetDTO.fromEntity(petRepository.save(pet)));
                }).orElse(ResponseEntity.badRequest().build())
        ).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um pet")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!petRepository.existsById(id)) return ResponseEntity.notFound().build();
        petRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}