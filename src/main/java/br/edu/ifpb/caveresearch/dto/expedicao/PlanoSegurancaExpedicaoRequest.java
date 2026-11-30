package br.edu.ifpb.caveresearch.dto.expedicao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados obrigatorios do plano de seguranca vinculado a expedicao")
public record PlanoSegurancaExpedicaoRequest(
    @NotBlank @Size(max = 500)
    @Schema(example = "Retorno pelo trajeto principal e conferencia no ponto externo")
    String procedimentosEvacuacao,

    @NotBlank @Size(max = 100)
    @Schema(example = "Base externa da caverna")
    String pontoExternoEncontro,

    @NotNull @Positive
    @Schema(example = "2")
    Integer tempoMaximoSemComunicacaoHoras,

    @NotBlank @Size(max = 20)
    @Schema(example = "193")
    String telefoneEmergencia,

    @NotNull
    @Schema(example = "false")
    Boolean necessitaEquipeMedica
) {
}