package fiap.com.br.clyvovet.repository;

import fiap.com.br.clyvovet.model.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByTutorId(Long tutorId);
    Page<Pet> findByEspecieIgnoreCase(String especie, Pageable pageable);
    List<Pet> findByNomeContainingIgnoreCase(String nome);
}