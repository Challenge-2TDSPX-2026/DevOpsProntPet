package fiap.com.br.clyvovet.dto;

import fiap.com.br.clyvovet.model.Consulta;
import fiap.com.br.clyvovet.model.Pet;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ConsultaDTO {

    private Long id;

    @NotNull(message = "ID do pet é obrigatório")
    private Long petId;

    private String nomePet;

    @NotBlank
    private String veterinario;

    @NotNull
    private LocalDateTime dataConsulta;

    @NotBlank
    private String motivo;

    private String diagnostico;
    private String tratamento;
    private Consulta.StatusConsulta status;

    public static ConsultaDTO fromEntity(Consulta c) {
        return ConsultaDTO.builder()
                .id(c.getId()).petId(c.getPet().getId())
                .nomePet(c.getPet().getNome())
                .veterinario(c.getVeterinario())
                .dataConsulta(c.getDataConsulta())
                .motivo(c.getMotivo()).diagnostico(c.getDiagnostico())
                .tratamento(c.getTratamento()).status(c.getStatus()).build();
    }

    public Consulta toEntity(Pet pet) {
        Consulta c = new Consulta();
        c.setId(id); c.setPet(pet); c.setVeterinario(veterinario);
        c.setDataConsulta(dataConsulta); c.setMotivo(motivo);
        c.setDiagnostico(diagnostico); c.setTratamento(tratamento);
        c.setStatus(status != null ? status : Consulta.StatusConsulta.AGENDADA);
        return c;
    }
}