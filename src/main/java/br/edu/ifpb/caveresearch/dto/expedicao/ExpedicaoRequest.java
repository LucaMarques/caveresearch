package br.edu.ifpb.caveresearch.dto.expedicao;

import br.edu.ifpb.caveresearch.model.enums.SituacaoExpedicao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Dados para cadastro ou atualizacao de uma expedicao")
public record ExpedicaoRequest(
    @NotBlank @Size(max = 50)
    @Schema(example = "EXP-2026-001")
    String codigo,

    @NotBlank @Size(max = 100)
    @Schema(example = "Expedicao Espeleologica Cristal")
    String titulo,

    @NotBlank @Size(max = 500)
    @Schema(example = "Levantamento topografico e coleta mineralogica")
    String objetivo,

    @NotNull
    @Schema(example = "2026-12-10T08:00:00")
    LocalDateTime inicioPrevisto,

    @NotNull
    @Schema(example = "2026-12-12T18:00:00")
    LocalDateTime terminoPrevisto,

    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)
    @Schema(example = "5000.00")
    BigDecimal orcamentoAprovado,

    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)
    @Schema(example = "0.00")
    BigDecimal custoRealizado,

    @NotNull @Positive
    @Schema(example = "8")
    Integer quantidadeMaximaParticipantes,

    @NotNull
    @Schema(example = "PLANEJADA")
    SituacaoExpedicao situacao,

    @NotNull
    @Schema(example = "false")
    Boolean cancelamentoEmergencial,

    @NotNull @Positive
    @Schema(description = "ID da caverna da expedicao", example = "1")
    Long idCaverna,

    @Schema(description = "Lista de IDs dos setores da caverna visitados na expedicao", example = "[1, 2]")
    List<@NotNull @Positive Long> idsSetores,

    @NotNull @Valid
    PlanoSegurancaExpedicaoRequest planoSeguranca
) {
}