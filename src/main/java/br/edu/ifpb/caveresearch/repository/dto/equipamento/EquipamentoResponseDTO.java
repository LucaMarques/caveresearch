package br.edu.ifpb.caveresearch.repository.dto.equipamento;

import java.math.BigDecimal;

import br.edu.ifpb.caveresearch.model.enums.*;
import java.time.LocalDate;

public record EquipamentoResponseDTO(
        Long idEquipamento,
        String codigoPatrimonial,
        String nomeEquipamento,
        TipoEquipamento tipoEquipamento,
        String fabricante,
        BigDecimal valorAquisicao,
        LocalDate dataCompra,
        LocalDate dataUltimaManutencao,
        SituacaoEquipamento situacaoEquipamento,
        Boolean exigeCalibracao
) {}