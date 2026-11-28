package br.edu.ifpb.caveresearch.dto.setor;

import br.edu.ifpb.caveresearch.model.enums.NivelDificuldadeSetor;
import br.edu.ifpb.caveresearch.model.enums.SituacaoSetor;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Dados para cadastro ou substituicao de um setor de pesquisa")
public class SetorPesquisaRequest {
    @NotBlank @Size(max = 255)
    @Schema(example = "Salao Principal")
    private String denominacao;
    @NotNull
    @Schema(example = "BAIXO")
    private NivelDificuldadeSetor dificuldade;
    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)
    @Schema(example = "36.20")
    private BigDecimal profundidadeMaxima;
    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)
    @Schema(example = "410.00")
    private BigDecimal extensaoAproximada;
    @NotBlank @Size(max = 500)
    @Schema(example = "Setor utilizado para observacao cientifica.")
    private String descricao;
    @NotNull
    private Boolean riscoInundacao;
    @NotNull
    @Schema(example = "SECO")
    private SituacaoSetor situacaoSetor;
    @NotNull @Positive
    @Schema(description = "Identificador de uma caverna existente", example = "1")
    private Long idCaverna;
}
