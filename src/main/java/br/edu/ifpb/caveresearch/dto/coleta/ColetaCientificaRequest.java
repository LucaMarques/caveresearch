package br.edu.ifpb.caveresearch.dto.coleta;

import br.edu.ifpb.caveresearch.model.enums.SituacaoValidacaoColeta;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ColetaCientificaRequest(
        @NotNull
        LocalDateTime dataHoraColeta,

        @NotBlank
        @Size(max = 100)
        String metodoEmpregado,

        @NotBlank
        @Size(max = 255)
        String descricaoPonto,

        @Digits(integer = 4, fraction = 2)
        BigDecimal temperatura,

        @DecimalMin("0.0")
        @DecimalMax("100.0")
        @Digits(integer = 3, fraction = 2)
        BigDecimal umidadeRelativa,

        @PositiveOrZero
        @Digits(integer = 8, fraction = 2)
        BigDecimal profundidade,

        @Size(max = 500)
        String observacoes,

        @NotNull
        SituacaoValidacaoColeta situacaoDeValidacao,

        @NotNull
        @Positive
        Long idPesquisador,

        @NotNull
        @Positive
        Long idSetor,

        @NotNull
        @Positive
        Long idExpedicao

) {
}
