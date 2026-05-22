package fiap.com.br.clyvovet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultas")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "pet_id", nullable = false)
    @NotNull(message = "Pet é obrigatório")
    private Pet pet;

    @NotBlank(message = "Veterinário é obrigatório")
    private String veterinario;

    @NotNull(message = "Data da consulta é obrigatória")
    private LocalDateTime dataConsulta;

    @NotBlank(message = "Motivo é obrigatório")
    private String motivo;

    private String diagnostico;
    private String tratamento;

    @Enumerated(EnumType.STRING)
    private StatusConsulta status;

    public enum StatusConsulta {
        AGENDADA, REALIZADA, CANCELADA
    }
}