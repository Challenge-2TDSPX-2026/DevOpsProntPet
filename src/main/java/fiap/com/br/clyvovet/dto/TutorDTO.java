package fiap.com.br.clyvovet.dto;

import fiap.com.br.clyvovet.model.Tutor;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TutorDTO {

    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    @NotBlank @Email
    private String email;

    @NotBlank
    private String telefone;

    @NotBlank
    private String cpf;

    private LocalDate dataCadastro;

    public static TutorDTO fromEntity(Tutor t) {
        return TutorDTO.builder()
                .id(t.getId()).nome(t.getNome()).email(t.getEmail())
                .telefone(t.getTelefone()).cpf(t.getCpf())
                .dataCadastro(t.getDataCadastro()).build();
    }

    public Tutor toEntity() {
        Tutor t = new Tutor();
        t.setId(id); t.setNome(nome); t.setEmail(email);
        t.setTelefone(telefone); t.setCpf(cpf);
        return t;
    }
}