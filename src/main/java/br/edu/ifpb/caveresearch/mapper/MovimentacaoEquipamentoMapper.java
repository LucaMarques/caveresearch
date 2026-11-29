package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.movimentacaoEquipamento.MovimentacaoEquipamentoRequest;
import br.edu.ifpb.caveresearch.dto.movimentacaoEquipamento.MovimentacaoEquipamentoResponse;
import br.edu.ifpb.caveresearch.model.entity.MovimentacaoEquipamento;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class MovimentacaoEquipamentoMapper {
    private final ModelMapper mapper = new ModelMapper();

    public MovimentacaoEquipamentoMapper() {
        mapper.createTypeMap(MovimentacaoEquipamentoRequest.class, MovimentacaoEquipamento.class)
                .setConverter(context -> {
                    MovimentacaoEquipamentoRequest dto = context.getSource();

                    return MovimentacaoEquipamento.builder()
                            .dataHoraRetirada(dto.dataHoraRetirada())
                            .dataHoraDevolucaoEfetiva(dto.dataHoraDevolucaoEfetiva())
                            .dataHoraDevolucaoPrevista(dto.dataHoraDevolucaoPrevista())
                            .estadoSaida(dto.estadoSaida())
                            .estadoRetorno(dto.estadoRetorno())
                            .custoAvaria(dto.custoAvaria())
                            .build();
                });

    }

    public MovimentacaoEquipamento toEntity(MovimentacaoEquipamentoRequest dto) {
        return mapper.map(dto, MovimentacaoEquipamento.class);
    }

    public MovimentacaoEquipamentoResponse toDTO(MovimentacaoEquipamento m) {
        return new MovimentacaoEquipamentoResponse(
                m.getIdMovimentacao(),
                m.getDataHoraRetirada(),
                m.getDataHoraDevolucaoPrevista(),
                m.getDataHoraDevolucaoEfetiva(),
                m.getEstadoSaida(),
                m.getEstadoRetorno(),
                m.getCustoAvaria(),
                m.getEquipamento().getIdEquipamento(),
                m.getExpedicao().getIdExpedicao(),
                m.getPessoaResponsavel().getIdPessoa()
        );
    }
}
