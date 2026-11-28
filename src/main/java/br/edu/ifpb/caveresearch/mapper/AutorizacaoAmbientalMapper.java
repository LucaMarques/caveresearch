package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.autorizacao.AutorizacaoAmbientalRequest;
import br.edu.ifpb.caveresearch.dto.autorizacao.AutorizacaoAmbientalResponse;
import br.edu.ifpb.caveresearch.model.entity.AutorizacaoAmbiental;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.stereotype.Component;

@Component
public class AutorizacaoAmbientalMapper {
    private final ModelMapper mapper;

    public AutorizacaoAmbientalMapper() {
        mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        mapper.createTypeMap(AutorizacaoAmbientalRequest.class, AutorizacaoAmbiental.class).addMappings(mapping -> {
            mapping.skip(AutorizacaoAmbiental::setIdAutorizacaoAmbiental);
            mapping.skip(AutorizacaoAmbiental::setExpedicao);
            mapping.skip(AutorizacaoAmbiental::setArquivoPdfAssinado);
        });
    }

    public void atualizar(AutorizacaoAmbientalRequest request, AutorizacaoAmbiental entidade) { mapper.map(request, entidade); }

    public AutorizacaoAmbientalResponse paraResponse(AutorizacaoAmbiental entidade) {
        return new AutorizacaoAmbientalResponse(entidade.getIdAutorizacaoAmbiental(), entidade.getNumero(), entidade.getOrgaoEmissor(), entidade.getDataEmissao(), entidade.getDataValidade(), entidade.getSituacao(), entidade.getObservacoes(),
                entidade.getExpedicao().getIdExpedicao(), entidade.getArquivoPdfAssinado() != null);
    }
}
