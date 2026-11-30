package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.participacao.ParticipacaoExpedicaoRequest;
import br.edu.ifpb.caveresearch.dto.participacao.ParticipacaoExpedicaoResponse;
import br.edu.ifpb.caveresearch.model.entity.ParticipacaoExpedicao;
import org.springframework.stereotype.Component;

@Component
public class ParticipacaoExpedicaoMapper {

  public void atualizarEntidade(ParticipacaoExpedicaoRequest dto, ParticipacaoExpedicao entidade) {
    entidade.setPapel(dto.papel());
    entidade.setDataConfirmacao(dto.dataConfirmacao());
    entidade.setValorDiaria(dto.valorDiaria());
    entidade.setQuantidadePrevistaDias(dto.quantidadePrevistaDias());
    entidade.setPresencaConfirmada(dto.presencaConfirmada());
    entidade.setObservacoes(dto.observacoes());
  }

  public ParticipacaoExpedicaoResponse toDTO(ParticipacaoExpedicao p) {
    return new ParticipacaoExpedicaoResponse(
        p.getIdParticipacaoExpedicao(),
        p.getExpedicao().getIdExpedicao(),
        p.getExpedicao().getCodigo(),
        p.getPessoa().getIdPessoa(),
        p.getPessoa().getNome(),
        p.getPapel(),
        p.getDataConfirmacao(),
        p.getValorDiaria(),
        p.getQuantidadePrevistaDias(),
        p.isPresencaConfirmada(),
        p.getObservacoes()
    );
  }
}