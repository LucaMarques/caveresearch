package br.edu.ifpb.caveresearch.dto.expedicao;

import br.edu.ifpb.caveresearch.model.enums.SituacaoExpedicao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ExpedicaoResponse(
    Long idExpedicao,
    String codigo,
    String titulo,
    String objetivo,
    LocalDateTime inicioPrevisto,
    LocalDateTime terminoPrevisto,
    BigDecimal orcamentoAprovado,
    BigDecimal custoRealizado,
    Integer quantidadeMaximaParticipantes,
    SituacaoExpedicao situacao,
    boolean cancelamentoEmergencial,
    Long idCaverna,
    String nomeCaverna,
    List<Long> idsSetores,
    Long idPlanoSeguranca
) {
}