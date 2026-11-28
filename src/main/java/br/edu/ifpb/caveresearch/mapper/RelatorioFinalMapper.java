package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.relatorio.RelatorioFinalRequest;
import br.edu.ifpb.caveresearch.dto.relatorio.RelatorioFinalResponse;
import br.edu.ifpb.caveresearch.model.entity.RelatorioFinal;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.stereotype.Component;

@Component
public class RelatorioFinalMapper {
    private final ModelMapper mapper;

    public RelatorioFinalMapper() {
        mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        mapper.createTypeMap(RelatorioFinalRequest.class, RelatorioFinal.class).addMappings(mapping -> {
            mapping.skip(RelatorioFinal::setIdRelatorioFinal);
            mapping.skip(RelatorioFinal::setExpedicao);
            mapping.skip(RelatorioFinal::setArquivoCompleto);
        });
    }

    public void atualizar(RelatorioFinalRequest request, RelatorioFinal entidade) { mapper.map(request, entidade); }

    public RelatorioFinalResponse paraResponse(RelatorioFinal entidade) {
        return new RelatorioFinalResponse(entidade.getIdRelatorioFinal(), entidade.getTitulo(), entidade.getResumo(), entidade.getDataSubmissao(), entidade.getNumeroTotalPaginas(), entidade.getSituacao(), entidade.isPublicacaoAutorizada(),
                entidade.getExpedicao().getIdExpedicao(), entidade.getArquivoCompleto() != null);
    }
}
