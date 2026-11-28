
package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.amostra.AmostraRequest;
import br.edu.ifpb.caveresearch.model.entity.Amostra;
import br.edu.ifpb.caveresearch.dto.amostra.AmostraRequest;
import br.edu.ifpb.caveresearch.dto.amostra.AmostraResponse;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class AmostraMapper {

    private final ModelMapper mapper = new ModelMapper();

    public AmostraMapper() {
        mapper.createTypeMap(AmostraRequest.class, Amostra.class
        ).setConverter(context -> {

            AmostraRequest dto = context.getSource();

            return Amostra.builder()
                    .codigoCampo(dto.codigoCampo())
                    .massaOuVolume(dto.massaOuVolume())
                    .unidadeMedida(dto.unidadeMedida())
                    .dataAcondicionamento(dto.dataAcondicionamento())
                    .categoria(dto.categoria())
                    .condicaoConservacao(dto.condicaoConservacao())
                    .materialPerigoso(dto.materialPerigoso())
                    .observacoes(dto.observacoes())
                    .build();
        });
    }

    public Amostra toEntity(AmostraRequest dto) {
        return mapper.map(dto, Amostra.class);
    }

    public AmostraResponse toDTO(Amostra a) {
        return new AmostraResponse(
                a.getIdAmostra(),
                a.getCodigoCampo(),
                a.getMassaOuVolume(),
                a.getUnidadeMedida(),
                a.getDataAcondicionamento(),
                a.getCategoria(),
                a.getCondicaoConservacao(),
                a.isMaterialPerigoso(),
                a.getObservacoes(),
                a.getColeta().getIdColeta()
        );
    }
}
