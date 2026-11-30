package br.edu.ifpb.caveresearch.dto.pessoa;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados de endereco residencial")
public record EnderecoRequest(
    @NotBlank @Size(max = 120)
    @Schema(example = "Rua das Cavernas")
    String logradouro,

    @NotBlank @Size(max = 10)
    @Schema(example = "120")
    String numero,

    @Size(max = 100)
    @Schema(example = "Apto 101")
    String complemento,

    @NotBlank @Size(max = 80)
    @Schema(example = "Centro")
    String bairro,

    @NotBlank @Size(max = 80)
    @Schema(example = "Joao Pessoa")
    String cidade,

    @NotBlank @Pattern(regexp = "[A-Z]{2}", message = "Deve conter a sigla da UF com 2 letras maiúsculas")
    @Schema(example = "PB")
    String unidadeFederativa,

    @NotBlank @Pattern(regexp = "\\d{8}", message = "CEP deve conter exatamente 8 dígitos numéricos")
    @Schema(example = "58000000")
    String cep
) {
}
