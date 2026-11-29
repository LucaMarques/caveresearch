package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.coleta.ColetaCientificaRequest;
import br.edu.ifpb.caveresearch.dto.coleta.ColetaCientificaResponse;
import br.edu.ifpb.caveresearch.model.entity.ColetaCientifica;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class ColetaCientificaMapper {
    private final ModelMapper mapper = new ModelMapper();

    public ColetaCientificaMapper() {
        mapper.createTypeMap(ColetaCientificaRequest.class, ColetaCientifica.class)
                .setConverter(context -> {
                    ColetaCientificaRequest dto = context.getSource();

                    return ColetaCientifica.builder()
                            .dataHoraColeta(dto.dataHoraColeta())
                            .metodoEmpregado(dto.metodoEmpregado())
                            .descricaoPonto(dto.descricaoPonto())
                            .temperatura(dto.temperatura())
                            .umidadeRelativa(dto.umidadeRelativa())
                            .profundidade(dto.profundidade())
                            .observacoes(dto.observacoes())
                            .situacaoDeValidacao(dto.situacaoDeValidacao())
                            .build();
                });
    }

    public ColetaCientifica toEntity(ColetaCientificaRequest dto) {
        return mapper.map(dto, ColetaCientifica.class);
    }

    public ColetaCientificaResponse toDTO(ColetaCientifica c) {
        return new ColetaCientificaResponse(
                c.getIdColeta(),
                c.getDataHoraColeta(),
                c.getMetodoEmpregado(),
                c.getDescricaoPonto(),
                c.getTemperatura(),
                c.getUmidadeRelativa(),
                c.getProfundidade(),
                c.getObservacoes(),
                c.getSituacaoDeValidacao(),
                c.getPesquisadorResponsavel().getIdPessoa(),
                c.getSetor().getIdSetor(),
                c.getExpedicao().getIdExpedicao()
        );
    }
}
