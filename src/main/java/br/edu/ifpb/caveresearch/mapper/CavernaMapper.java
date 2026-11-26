package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.caverna.CavernaRequest;
import br.edu.ifpb.caveresearch.dto.caverna.CavernaResponse;
import br.edu.ifpb.caveresearch.model.entity.Caverna;
import br.edu.ifpb.caveresearch.model.embeddable.Localizacao;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class CavernaMapper {
    private final ModelMapper mapper = new ModelMapper();

    public Caverna criar(CavernaRequest request) {
        Caverna caverna = new Caverna();
        atualizar(request, caverna);
        return caverna;
    }

    public void atualizar(CavernaRequest request, Caverna caverna) {
        caverna.setNomeOficial(request.getNomeOficial());
        caverna.setCodigoAmbiental(request.getCodigoAmbiental());
        caverna.setMunicipio(request.getMunicipio());
        caverna.setUnidadeFederativa(request.getUnidadeFederativa());
        caverna.setLocalizacao(mapper.map(request.getLocalizacao(), Localizacao.class));
        caverna.setAltitude(request.getAltitude());
        caverna.setExtensaoConhecida(request.getExtensaoConhecida());
        caverna.setDataUltimaInspecao(request.getDataUltimaInspecao());
        caverna.setAcessoPermitido(request.getAcessoPermitido());
    }

    public CavernaResponse paraResponse(Caverna caverna) {
        Localizacao local = caverna.getLocalizacao();
        return new CavernaResponse(caverna.getIdCaverna(), caverna.getNomeOficial(),
                caverna.getCodigoAmbiental(), caverna.getMunicipio(), caverna.getUnidadeFederativa(),
                local == null ? null : new CavernaResponse.LocalizacaoResponse(
                        local.getLatitude(), local.getLongitude(), local.getDatumGeodesico()),
                caverna.getAltitude(), caverna.getExtensaoConhecida(),
                caverna.getDataUltimaInspecao(), caverna.getAcessoPermitido());
    }
}
