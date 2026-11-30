package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoRequest;
import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoResponse;
import br.edu.ifpb.caveresearch.dto.expedicao.PlanoSegurancaExpedicaoRequest;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import br.edu.ifpb.caveresearch.model.entity.PlanoSeguranca;
import br.edu.ifpb.caveresearch.model.entity.SetorPesquisa;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExpedicaoMapper {

  public void atualizarEntidade(ExpedicaoRequest dto, Expedicao expedicao) {
    expedicao.setCodigo(dto.codigo());
    expedicao.setTitulo(dto.titulo());
    expedicao.setObjetivo(dto.objetivo());
    expedicao.setInicioPrevisto(dto.inicioPrevisto());
    expedicao.setTerminoPrevisto(dto.terminoPrevisto());
    expedicao.setOrcamentoAprovado(dto.orcamentoAprovado());
    expedicao.setCustoRealizado(dto.custoRealizado());
    expedicao.setQuantidadeMaximaParticipantes(dto.quantidadeMaximaParticipantes());
    expedicao.setSituacao(dto.situacao());
    expedicao.setCancelamentoEmergencial(dto.cancelamentoEmergencial());
  }

  public void atualizarPlano(PlanoSegurancaExpedicaoRequest dto, PlanoSeguranca plano) {
    plano.setProcedimentosEvacuacao(dto.procedimentosEvacuacao());
    plano.setPontoExternoEncontro(dto.pontoExternoEncontro());
    plano.setTempoMaximoSemComunicacaoHoras(dto.tempoMaximoSemComunicacaoHoras());
    plano.setTelefoneEmergencia(dto.telefoneEmergencia());
    plano.setNecessitaEquipeMedica(dto.necessitaEquipeMedica());
  }

  public ExpedicaoResponse toDTO(Expedicao e) {
    List<Long> idsSetores = e.getSetores() == null
        ? List.of()
        : e.getSetores().stream().map(SetorPesquisa::getIdSetor).toList();

    Long idPlano = e.getPlanoSeguranca() != null
        ? e.getPlanoSeguranca().getIdPlanoSeguranca()
        : null;

    return new ExpedicaoResponse(
        e.getIdExpedicao(),
        e.getCodigo(),
        e.getTitulo(),
        e.getObjetivo(),
        e.getInicioPrevisto(),
        e.getTerminoPrevisto(),
        e.getOrcamentoAprovado(),
        e.getCustoRealizado(),
        e.getQuantidadeMaximaParticipantes(),
        e.getSituacao(),
        e.isCancelamentoEmergencial(),
        e.getCaverna().getIdCaverna(),
        e.getCaverna().getNomeOficial(),
        idsSetores,
        idPlano
    );
  }
}