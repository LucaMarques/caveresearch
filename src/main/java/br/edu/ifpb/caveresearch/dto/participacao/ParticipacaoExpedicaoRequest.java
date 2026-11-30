package br.edu.ifpb.caveresearch.dto.participacao;

import br.edu.ifpb.caveresearch.model.enums.PapelParticipante;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Dados para cadastro ou atualizacao de participacao em expedicao")
public record ParticipacaoExpedicaoRequest(
    @NotNull @Positive
    @Schema(description = "ID da expedicao", example = "1")
    Long idExpedicao,

    @NotNull @Positive
    @Schema(description = "ID da pessoa (pesquisador ou guia)", example = "1")
    Long idPessoa,

    @NotNull
    @Schema(example = "PESQUISADOR")
    PapelParticipante papel,

    @NotNull
    @Schema(example = "2026-12-01")
    LocalDate dataConfirmacao,

    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)
    @Schema(example = "150.00")
    BigDecimal valorDiaria,

    @NotNull @Positive
    @Schema(example = "3")
    Integer quantidadePrevistaDias,

    @NotNull
    @Schema(example = "true")
    Boolean presencaConfirmada,

    @Size(max = 500)
    @Schema(example = "Responsavel pelo levantamento do setor principal")
    String observacoes
) {
}