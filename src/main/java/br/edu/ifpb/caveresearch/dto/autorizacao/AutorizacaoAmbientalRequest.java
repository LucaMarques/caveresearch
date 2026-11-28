package br.edu.ifpb.caveresearch.dto.autorizacao;

import java.time.LocalDate;
import br.edu.ifpb.caveresearch.model.enums.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Dados de autorizacao ambiental")
public class AutorizacaoAmbientalRequest {
    @NotBlank @Size(max = 50)
    @Schema(example = "AUT-001")
    private String numero;
    @NotBlank @Size(max = 100)
    @Schema(example = "Instituto Ambiental")
    private String orgaoEmissor;
    @NotNull
    @Schema(example = "2025-01-01")
    private LocalDate dataEmissao;
    @NotNull
    @Schema(example = "2027-01-01")
    private LocalDate dataValidade;
    @NotNull
    @Schema(example = "SOLICITADO")
    private SituacaoAutorizacao situacao;
    @Size(max = 500)
    @Schema(example = "Solicitacao em andamento")
    private String observacoes;
    @NotNull @Positive
    @Schema(description = "Identificador da expedicao", example = "1")
    private Long idExpedicao;
}
