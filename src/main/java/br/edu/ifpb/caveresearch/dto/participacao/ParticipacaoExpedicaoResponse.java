package br.edu.ifpb.caveresearch.dto.participacao;

import br.edu.ifpb.caveresearch.model.enums.PapelParticipante;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ParticipacaoExpedicaoResponse(
    Long idParticipacaoExpedicao,
    Long idExpedicao,
    String codigoExpedicao,
    Long idPessoa,
    String nomePessoa,
    PapelParticipante papel,
    LocalDate dataConfirmacao,
    BigDecimal valorDiaria,
    Integer quantidadePrevistaDias,
    boolean presencaConfirmada,
    String observacoes
) {
}