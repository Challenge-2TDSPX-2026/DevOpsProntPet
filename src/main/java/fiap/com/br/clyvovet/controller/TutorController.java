package fiap.com.br.clyvovet.controller;

import fiap.com.br.clyvovet.dto.TutorDTO;
import fiap.com.br.clyvovet.model.Tutor;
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
@RequestMapping("/tutores")
@RequiredArgsConstructor
@Tag(name = "Tutores", description = "Gerenciamento de tutores (donos dos pets)")
public class TutorController {

    private final TutorRepository tutorRepository;

    @GetMapping
    @Operation(summary = "Lista todos os tutores com paginação")
    public Page<TutorDTO> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nome") String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        return tutorRepository.findAll(pageable).map(TutorDTO::fromEntity);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca tutor por ID")
    public ResponseEntity<TutorDTO> buscarPorId(@PathVariable Long id) {
        return tutorRepository.findById(id)
                .map(t -> ResponseEntity.ok(TutorDTO.fromEntity(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar")
    @Operation(summary = "Busca tutores por nome")
    public List<TutorDTO> buscarPorNome(@RequestParam String nome) {
        return tutorRepository.findByNomeContainingIgnoreCase(nome)
                .stream().map(TutorDTO::fromEntity).toList();
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Busca tutor por e-mail")
    public ResponseEntity<TutorDTO> buscarPorEmail(@PathVariable String email) {
        return tutorRepository.findByEmail(email)
                .map(t -> ResponseEntity.ok(TutorDTO.fromEntity(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Cadastra um novo tutor")
    public ResponseEntity<TutorDTO> criar(@Valid @RequestBody TutorDTO dto) {
        Tutor tutor = tutorRepository.save(dto.toEntity());
        return ResponseEntity.status(201).body(TutorDTO.fromEntity(tutor));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza dados de um tutor")
    public ResponseEntity<TutorDTO> atualizar(
            @PathVariable Long id, @Valid @RequestBody TutorDTO dto) {
        return tutorRepository.findById(id).map(tutor -> {
            tutor.setNome(dto.getNome());
            tutor.setEmail(dto.getEmail());
            tutor.setTelefone(dto.getTelefone());
            tutor.setCpf(dto.getCpf());
            return ResponseEntity.ok(TutorDTO.fromEntity(tutorRepository.save(tutor)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um tutor")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!tutorRepository.existsById(id)) return ResponseEntity.notFound().build();
        tutorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}