package br.edu.ifpb.caveresearch.dto.guia;

import br.edu.ifpb.caveresearch.dto.pessoa.EnderecoRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Dados para cadastro ou atualizacao de guia de espeleologia")
public record GuiaEspeleologiaRequest(
    @NotBlank @Size(max = 100)
    @Schema(example = "Ryan")
    String nome,

    @NotBlank @Pattern(regexp = "\\d{11}", message = "CPF deve conter exatamente 11 dígitos numéricos")
    @Schema(example = "00000000004")
    String cpf,

    @NotNull @Past
    @Schema(example = "1995-05-19")
    LocalDate dataNascimento,

    @NotBlank @Email @Size(max = 254)
    @Schema(example = "ryan@caveresearch.local")
    String email,

    @NotBlank @Size(max = 20)
    @Schema(example = "83980000004")
    String telefone,

    @NotNull
    @Schema(example = "true")
    Boolean situacaoAtiva,

    @NotNull @Valid
    EnderecoRequest endereco,

    @NotNull @Positive
    @Schema(example = "1001")
    Integer numeroCredencial,

    @NotBlank @Size(max = 50)
    @Schema(example = "Avancado")
    String nivelCertificacao,

    @NotNull
    @Schema(example = "2028-12-31")
    LocalDate dataValidadeCertificacao,

    @NotNull @PositiveOrZero
    @Schema(example = "21")
    Integer qtdExpedicoesConcluidas
) {
}
