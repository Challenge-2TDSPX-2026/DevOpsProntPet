package fiap.com.br.clyvovet.service;

import fiap.com.br.clyvovet.dto.TutorDTO;
import fiap.com.br.clyvovet.model.Tutor;
import fiap.com.br.clyvovet.repository.TutorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TutorService {

    private final TutorRepository tutorRepository;

    public Page<TutorDTO> listar(int page, int size, String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        return tutorRepository.findAll(pageable).map(TutorDTO::fromEntity);
    }

    public ResponseEntity<TutorDTO> buscarPorId(Long id) {
        return tutorRepository.findById(id)
                .map(t -> ResponseEntity.ok(TutorDTO.fromEntity(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    public List<TutorDTO> buscarPorNome(String nome) {
        return tutorRepository.findByNomeContainingIgnoreCase(nome)
                .stream().map(TutorDTO::fromEntity).toList();
    }

    public ResponseEntity<TutorDTO> buscarPorEmail(String email) {
        return tutorRepository.findByEmail(email)
                .map(t -> ResponseEntity.ok(TutorDTO.fromEntity(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    public ResponseEntity<TutorDTO> criar(TutorDTO dto) {
        Tutor tutor = tutorRepository.save(dto.toEntity());
        return ResponseEntity.status(201).body(TutorDTO.fromEntity(tutor));
    }

    public ResponseEntity<TutorDTO> atualizar(Long id, TutorDTO dto) {
        return tutorRepository.findById(id).map(tutor -> {
            tutor.setNome(dto.getNome());
            tutor.setEmail(dto.getEmail());
            tutor.setTelefone(dto.getTelefone());
            tutor.setCpf(dto.getCpf());
            return ResponseEntity.ok(TutorDTO.fromEntity(tutorRepository.save(tutor)));
        }).orElse(ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deletar(Long id) {
        if (!tutorRepository.existsById(id)) return ResponseEntity.notFound().build();
        tutorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}