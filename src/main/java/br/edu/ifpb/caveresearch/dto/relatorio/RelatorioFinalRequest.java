package br.edu.ifpb.caveresearch.dto.relatorio;

import java.time.LocalDate;
import br.edu.ifpb.caveresearch.model.enums.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Dados de relatorio final")
public class RelatorioFinalRequest {
    @NotBlank @Size(max = 100)
    @Schema(example = "Relatorio da expedicao")
    private String titulo;
    @NotBlank @Size(max = 500)
    @Schema(example = "Resumo da pesquisa")
    private String resumo;
    @NotNull
    @Schema(example = "2025-01-01")
    private LocalDate dataSubmissao;
    @NotNull @Positive
    @Schema(example = "12")
    private Integer numeroTotalPaginas;
    @NotNull
    @Schema(example = "RASCUNHO")
    private SituacaoRelatorio situacao;
    @NotNull
    @Schema(example = "false")
    private Boolean publicacaoAutorizada;
    @NotNull @Positive
    @Schema(description = "Identificador da expedicao", example = "1")
    private Long idExpedicao;
}
