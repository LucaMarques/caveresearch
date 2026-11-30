package br.edu.ifpb.caveresearch.dto.pesquisador;

import br.edu.ifpb.caveresearch.dto.pessoa.EnderecoRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Dados para cadastro ou atualizacao de pesquisador")
public record PesquisadorRequest(
    @NotBlank @Size(max = 100)
    @Schema(example = "Thatyane")
    String nome,

    @NotBlank @Pattern(regexp = "\\d{11}", message = "CPF deve conter exatamente 11 dígitos numéricos")
    @Schema(example = "00000000003")
    String cpf,

    @NotNull @Past
    @Schema(example = "1999-05-15")
    LocalDate dataNascimento,

    @NotBlank @Email @Size(max = 254)
    @Schema(example = "thatyane@caveresearch.local")
    String email,

    @NotBlank @Size(max = 20)
    @Schema(example = "83990000003")
    String telefone,

    @NotNull
    @Schema(example = "true")
    Boolean situacaoAtiva,

    @NotNull @Valid
    EnderecoRequest endereco,

    @NotNull @Positive
    @Schema(example = "10003")
    Integer registroInstitucional,

    @NotBlank @Size(max = 100)
    @Schema(example = "Hidrologia")
    String areaPrincipalPesquisa,

    @NotBlank @Size(max = 50)
    @Schema(example = "Graduanda")
    String titulacao,

    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)
    @Schema(example = "150.00")
    BigDecimal valorDiarioBolsa
) {
}
