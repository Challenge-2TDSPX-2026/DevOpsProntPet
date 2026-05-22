package fiap.com.br.clyvovet.service;

import fiap.com.br.clyvovet.dto.PetDTO;
import fiap.com.br.clyvovet.model.Pet;
import fiap.com.br.clyvovet.repository.PetRepository;
import fiap.com.br.clyvovet.repository.TutorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;
    private final TutorRepository tutorRepository;

    public Page<PetDTO> listar(int page, int size) {
        return petRepository.findAll(PageRequest.of(page, size))
                .map(PetDTO::fromEntity);
    }

    public ResponseEntity<PetDTO> buscarPorId(Long id) {
        return petRepository.findById(id)
                .map(p -> ResponseEntity.ok(PetDTO.fromEntity(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    public List<PetDTO> buscarPorTutor(Long tutorId) {
        return petRepository.findByTutorId(tutorId)
                .stream().map(PetDTO::fromEntity).toList();
    }

    public Page<PetDTO> buscarPorEspecie(String especie, int page, int size) {
        return petRepository.findByEspecieIgnoreCase(especie, PageRequest.of(page, size))
                .map(PetDTO::fromEntity);
    }

    public ResponseEntity<?> criar(PetDTO dto) {
        return tutorRepository.findById(dto.getTutorId()).map(tutor -> {
            Pet pet = petRepository.save(dto.toEntity(tutor));
            return ResponseEntity.status(201).body(PetDTO.fromEntity(pet));
        }).orElse(ResponseEntity.badRequest().build());
    }

    public ResponseEntity<?> atualizar(Long id, PetDTO dto) {
        return petRepository.findById(id).map(pet ->
                tutorRepository.findById(dto.getTutorId()).map(tutor -> {
                    pet.setNome(dto.getNome());
                    pet.setEspecie(dto.getEspecie());
                    pet.setRaca(dto.getRaca());
                    pet.setDataNascimento(dto.getDataNascimento());
                    pet.setPeso(dto.getPeso());
                    pet.setTutor(tutor);
                    return ResponseEntity.ok(PetDTO.fromEntity(petRepository.save(pet)));
                }).orElse(ResponseEntity.badRequest().build())
        ).orElse(ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deletar(Long id) {
        if (!petRepository.existsById(id)) return ResponseEntity.notFound().build();
        petRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}