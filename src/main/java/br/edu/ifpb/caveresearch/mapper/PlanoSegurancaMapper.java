package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.plano.PlanoSegurancaRequest;
import br.edu.ifpb.caveresearch.dto.plano.PlanoSegurancaResponse;
import br.edu.ifpb.caveresearch.model.entity.PlanoSeguranca;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.stereotype.Component;

@Component
public class PlanoSegurancaMapper {
    private final ModelMapper mapper;

    public PlanoSegurancaMapper() {
        mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        mapper.createTypeMap(PlanoSegurancaRequest.class, PlanoSeguranca.class).addMappings(mapping -> {
            mapping.skip(PlanoSeguranca::setIdPlanoSeguranca);
            mapping.skip(PlanoSeguranca::setExpedicao);
            mapping.skip(PlanoSeguranca::setMapaRota);
        });
    }

    public void atualizar(PlanoSegurancaRequest request, PlanoSeguranca entidade) { mapper.map(request, entidade); }

    public PlanoSegurancaResponse paraResponse(PlanoSeguranca entidade) {
        return new PlanoSegurancaResponse(entidade.getIdPlanoSeguranca(), entidade.getProcedimentosEvacuacao(), entidade.getPontoExternoEncontro(), entidade.getTempoMaximoSemComunicacaoHoras(), entidade.getTelefoneEmergencia(), entidade.isNecessitaEquipeMedica(),
                entidade.getExpedicao().getIdExpedicao(), entidade.getMapaRota() != null);
    }
}
