package fiap.com.br.clyvovet.controller;

import fiap.com.br.clyvovet.dto.ConsultaDTO;
import fiap.com.br.clyvovet.model.Consulta;
import fiap.com.br.clyvovet.repository.ConsultaRepository;
import fiap.com.br.clyvovet.repository.PetRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/consultas")
@RequiredArgsConstructor
@Tag(name = "Consultas", description = "Gerenciamento de consultas veterinárias")
public class ConsultaController {

    private final ConsultaRepository consultaRepository;
    private final PetRepository petRepository;

    @GetMapping
    @Operation(summary = "Lista todas as consultas com paginação")
    public Page<ConsultaDTO> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return consultaRepository.findAll(
                        PageRequest.of(page, size, Sort.by("dataConsulta").descending()))
                .map(ConsultaDTO::fromEntity);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca consulta por ID")
    public ResponseEntity<ConsultaDTO> buscarPorId(@PathVariable Long id) {
        return consultaRepository.findById(id)
                .map(c -> ResponseEntity.ok(ConsultaDTO.fromEntity(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/pet/{petId}")
    @Operation(summary = "Lista consultas de um pet")
    public Page<ConsultaDTO> buscarPorPet(
            @PathVariable Long petId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return consultaRepository.findByPetId(petId, PageRequest.of(page, size))
                .map(ConsultaDTO::fromEntity);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Lista consultas por status")
    public List<ConsultaDTO> buscarPorStatus(@PathVariable Consulta.StatusConsulta status) {
        return consultaRepository.findByStatus(status)
                .stream().map(ConsultaDTO::fromEntity).toList();
    }

    @PostMapping
    @Operation(summary = "Agenda uma nova consulta")
    public ResponseEntity<?> criar(@Valid @RequestBody ConsultaDTO dto) {
        return petRepository.findById(dto.getPetId()).map(pet -> {
            Consulta c = consultaRepository.save(dto.toEntity(pet));
            return ResponseEntity.status(201).body(ConsultaDTO.fromEntity(c));
        }).orElse(ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma consulta")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @Valid @RequestBody ConsultaDTO dto) {
        return consultaRepository.findById(id).map(c ->
                petRepository.findById(dto.getPetId()).map(pet -> {
                    c.setPet(pet); c.setVeterinario(dto.getVeterinario());
                    c.setDataConsulta(dto.getDataConsulta()); c.setMotivo(dto.getMotivo());
                    c.setDiagnostico(dto.getDiagnostico()); c.setTratamento(dto.getTratamento());
                    c.setStatus(dto.getStatus());
                    return ResponseEntity.ok(ConsultaDTO.fromEntity(consultaRepository.save(c)));
                }).orElse(ResponseEntity.badRequest().build())
        ).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma consulta")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!consultaRepository.existsById(id)) return ResponseEntity.notFound().build();
        consultaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}