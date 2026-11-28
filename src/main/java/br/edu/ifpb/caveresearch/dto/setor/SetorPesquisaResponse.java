package br.edu.ifpb.caveresearch.dto.setor;

import br.edu.ifpb.caveresearch.model.enums.NivelDificuldadeSetor;
import br.edu.ifpb.caveresearch.model.enums.SituacaoSetor;
import java.math.BigDecimal;

public record SetorPesquisaResponse(Long idSetor, String denominacao, NivelDificuldadeSetor dificuldade,
        BigDecimal profundidadeMaxima, BigDecimal extensaoAproximada, String descricao,
        Boolean riscoInundacao, SituacaoSetor situacaoSetor, Long idCaverna) { }
