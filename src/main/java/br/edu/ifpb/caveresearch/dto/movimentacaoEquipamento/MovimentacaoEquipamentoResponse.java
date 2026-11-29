package br.edu.ifpb.caveresearch.dto.movimentacaoEquipamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimentacaoEquipamentoResponse(
        Long idMovimentacao,
        LocalDateTime dataHoraRetirada,
        LocalDateTime dataHoraDevolucaoPrevista,
        LocalDateTime dataHoraDevolucaoEfetiva,
        String estadoSaida,
        String estadoRetorno,
        BigDecimal custoAvaria,
        Long idEquipamento,
        Long idExpedicao,
        Long idPessoaResponsavel
) {
}
