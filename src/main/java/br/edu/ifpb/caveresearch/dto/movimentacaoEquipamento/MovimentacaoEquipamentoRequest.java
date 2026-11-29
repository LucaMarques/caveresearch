package br.edu.ifpb.caveresearch.dto.movimentacaoEquipamento;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimentacaoEquipamentoRequest(
        @NotNull
        LocalDateTime dataHoraRetirada,

        @NotNull
        LocalDateTime dataHoraDevolucaoPrevista,

        LocalDateTime dataHoraDevolucaoEfetiva,

        @NotBlank
        @Size(max = 500)
        String estadoSaida,

        @Size(max = 500)
        String estadoRetorno,

        @PositiveOrZero
        @Digits(integer = 8, fraction = 2)
        BigDecimal custoAvaria,

        @NotNull
        @Positive
        Long idEquipamento,

        @NotNull
        @Positive
        Long idExpedicao,

        @NotNull
        @Positive
        Long idPessoaResponsavel
) {
}
