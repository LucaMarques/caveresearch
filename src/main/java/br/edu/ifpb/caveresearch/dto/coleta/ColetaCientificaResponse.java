package br.edu.ifpb.caveresearch.dto.coleta;

import br.edu.ifpb.caveresearch.model.enums.SituacaoValidacaoColeta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ColetaCientificaResponse(
        Long idColeta,
        LocalDateTime dataHoraColeta,
        String metodoEmpregado,
        String descricaoPonto,
        BigDecimal temperatura,
        BigDecimal umidadeRelativa,
        BigDecimal profundidade,
        String observacoes,
        SituacaoValidacaoColeta situacaoDeValidacao,
        Long idPesquisador,
        Long idSetor,
        Long idExpedicao
) {
}
