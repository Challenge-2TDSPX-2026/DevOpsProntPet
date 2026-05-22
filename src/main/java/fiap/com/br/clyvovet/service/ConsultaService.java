package fiap.com.br.clyvovet.service;

import fiap.com.br.clyvovet.dto.ConsultaDTO;
import fiap.com.br.clyvovet.model.Consulta;
import fiap.com.br.clyvovet.repository.ConsultaRepository;
import fiap.com.br.clyvovet.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PetRepository petRepository;

    public Page<ConsultaDTO> listar(int page, int size) {
        return consultaRepository.findAll(
                        PageRequest.of(page, size, Sort.by("dataConsulta").descending()))
                .map(ConsultaDTO::fromEntity);
    }

    public ResponseEntity<ConsultaDTO> buscarPorId(Long id) {
        return consultaRepository.findById(id)
                .map(c -> ResponseEntity.ok(ConsultaDTO.fromEntity(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    public Page<ConsultaDTO> buscarPorPet(Long petId, int page, int size) {
        return consultaRepository.findByPetId(petId, PageRequest.of(page, size))
                .map(ConsultaDTO::fromEntity);
    }

    public List<ConsultaDTO> buscarPorStatus(Consulta.StatusConsulta status) {
        return consultaRepository.findByStatus(status)
                .stream().map(ConsultaDTO::fromEntity).toList();
    }

    public ResponseEntity<?> criar(ConsultaDTO dto) {
        return petRepository.findById(dto.getPetId()).map(pet -> {
            Consulta c = consultaRepository.save(dto.toEntity(pet));
            return ResponseEntity.status(201).body(ConsultaDTO.fromEntity(c));
        }).orElse(ResponseEntity.badRequest().build());
    }

    public ResponseEntity<?> atualizar(Long id, ConsultaDTO dto) {
        return consultaRepository.findById(id).map(c ->
                petRepository.findById(dto.getPetId()).map(pet -> {
                    c.setPet(pet);
                    c.setVeterinario(dto.getVeterinario());
                    c.setDataConsulta(dto.getDataConsulta());
                    c.setMotivo(dto.getMotivo());
                    c.setDiagnostico(dto.getDiagnostico());
                    c.setTratamento(dto.getTratamento());
                    c.setStatus(dto.getStatus());
                    return ResponseEntity.ok(ConsultaDTO.fromEntity(consultaRepository.save(c)));
                }).orElse(ResponseEntity.badRequest().build())
        ).orElse(ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deletar(Long id) {
        if (!consultaRepository.existsById(id)) return ResponseEntity.notFound().build();
        consultaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}