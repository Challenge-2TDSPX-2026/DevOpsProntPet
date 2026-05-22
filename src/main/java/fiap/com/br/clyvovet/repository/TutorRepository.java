package fiap.com.br.clyvovet.repository;

import fiap.com.br.clyvovet.model.Tutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TutorRepository extends JpaRepository<Tutor, Long> {
    Optional<Tutor> findByEmail(String email);
    Optional<Tutor> findByCpf(String cpf);
    List<Tutor> findByNomeContainingIgnoreCase(String nome);
}