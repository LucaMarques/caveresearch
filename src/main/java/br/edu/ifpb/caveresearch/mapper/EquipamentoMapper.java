package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.model.entity.Equipamento;
import br.edu.ifpb.caveresearch.repository.dto.equipamento.EquipamentoRequestDTO;
import br.edu.ifpb.caveresearch.repository.dto.equipamento.EquipamentoResponseDTO;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class EquipamentoMapper {

    private final ModelMapper mapper = new ModelMapper();

    public EquipamentoMapper() {
        mapper.createTypeMap(EquipamentoRequestDTO.class, Equipamento.class
        ).setConverter(context -> {

            EquipamentoRequestDTO dto = context.getSource();

            return Equipamento.builder()
                    .codigoPatrimonial(dto.codigoPatrimonial())
                    .nomeEquipamento(dto.nomeEquipamento())
                    .tipoEquipamento(dto.tipoEquipamento())
                    .fabricante(dto.fabricante())
                    .valorAquisicao(dto.valorAquisicao())
                    .dataCompra(dto.dataCompra())
                    .dataUltimaManutencao(dto.dataUltimaManutencao())
                    .situacaoEquipamento(dto.situacaoEquipamento())
                    .exigeCalibracao(dto.exigeCalibracao())
                    .build();
        });
    }

    public Equipamento toEntity(EquipamentoRequestDTO dto) {
        return mapper.map(dto, Equipamento.class);
    }

    public EquipamentoResponseDTO toDTO(Equipamento e) {
        return new EquipamentoResponseDTO(
                e.getIdEquipamento(),
                e.getCodigoPatrimonial(),
                e.getNomeEquipamento(),
                e.getTipoEquipamento(),
                e.getFabricante(),
                e.getValorAquisicao(),
                e.getDataCompra(),
                e.getDataUltimaManutencao(),
                e.getSituacaoEquipamento(),
                e.getExigeCalibracao()
        );
    }
}

