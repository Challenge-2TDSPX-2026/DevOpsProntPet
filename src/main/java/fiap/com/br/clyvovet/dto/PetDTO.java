package fiap.com.br.clyvovet.dto;

import fiap.com.br.clyvovet.model.Pet;
import fiap.com.br.clyvovet.model.Tutor;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PetDTO {

    private Long id;

    @NotBlank
    private String nome;

    @NotBlank
    private String especie;

    @NotBlank
    private String raca;

    @NotNull @Past
    private LocalDate dataNascimento;

    private Double peso;

    @NotNull(message = "ID do tutor é obrigatório")
    private Long tutorId;

    private String nomeTutor;

    public static PetDTO fromEntity(Pet p) {
        return PetDTO.builder()
                .id(p.getId()).nome(p.getNome()).especie(p.getEspecie())
                .raca(p.getRaca()).dataNascimento(p.getDataNascimento())
                .peso(p.getPeso())
                .tutorId(p.getTutor().getId())
                .nomeTutor(p.getTutor().getNome()).build();
    }

    public Pet toEntity(Tutor tutor) {
        Pet p = new Pet();
        p.setId(id); p.setNome(nome); p.setEspecie(especie);
        p.setRaca(raca); p.setDataNascimento(dataNascimento);
        p.setPeso(peso); p.setTutor(tutor);
        return p;
    }
}