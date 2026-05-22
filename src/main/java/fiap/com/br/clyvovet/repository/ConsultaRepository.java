package fiap.com.br.clyvovet.repository;

import fiap.com.br.clyvovet.model.Consulta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    Page<Consulta> findByPetId(Long petId, Pageable pageable);
    List<Consulta> findByStatus(Consulta.StatusConsulta status);
    List<Consulta> findByVeterinarioContainingIgnoreCase(String veterinario);
}