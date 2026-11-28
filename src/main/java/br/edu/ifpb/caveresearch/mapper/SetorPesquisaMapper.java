package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.setor.SetorPesquisaRequest;
import br.edu.ifpb.caveresearch.dto.setor.SetorPesquisaResponse;
import br.edu.ifpb.caveresearch.model.entity.SetorPesquisa;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.stereotype.Component;

@Component
public class SetorPesquisaMapper {
    private final ModelMapper mapper;

    public SetorPesquisaMapper() {
        mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        mapper.createTypeMap(SetorPesquisaRequest.class, SetorPesquisa.class).addMappings(mapping -> {
            mapping.skip(SetorPesquisa::setIdSetor);
            mapping.skip(SetorPesquisa::setCaverna);
        });
    }

    public void atualizar(SetorPesquisaRequest request, SetorPesquisa setor) {
        mapper.map(request, setor);
    }

    public SetorPesquisaResponse paraResponse(SetorPesquisa setor) {
        return new SetorPesquisaResponse(setor.getIdSetor(), setor.getDenominacao(), setor.getDificuldade(),
                setor.getProfundidadeMaxima(), setor.getExtensaoAproximada(), setor.getDescricao(),
                setor.getRiscoInundacao(), setor.getSituacaoSetor(), setor.getCaverna().getIdCaverna());
    }
}
