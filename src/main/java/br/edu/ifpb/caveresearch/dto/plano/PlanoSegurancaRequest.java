package br.edu.ifpb.caveresearch.dto.plano;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Dados de plano de seguranca")
public class PlanoSegurancaRequest {
    @NotBlank @Size(max = 500)
    @Schema(example = "Rota de evacuacao")
    private String procedimentosEvacuacao;
    @NotBlank @Size(max = 100)
    @Schema(example = "Base externa")
    private String pontoExternoEncontro;
    @NotNull @Positive
    @Schema(example = "2")
    private Integer tempoMaximoSemComunicacaoHoras;
    @NotBlank @Size(max = 20)
    @Schema(example = "193")
    private String telefoneEmergencia;
    @NotNull
    @Schema(example = "false")
    private Boolean necessitaEquipeMedica;
    @NotNull @Positive
    @Schema(description = "Identificador da expedicao", example = "1")
    private Long idExpedicao;
}
