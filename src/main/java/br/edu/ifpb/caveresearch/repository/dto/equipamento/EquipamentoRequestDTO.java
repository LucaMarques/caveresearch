package br.edu.ifpb.caveresearch.repository.dto.equipamento;

import br.edu.ifpb.caveresearch.model.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EquipamentoRequestDTO(
        @NotBlank @Size(max = 100)
        String codigoPatrimonial,

        @NotBlank @Size(max = 255)
        String nomeEquipamento,

        @NotNull
        TipoEquipamento tipoEquipamento,

        @NotBlank @Size(max = 100)
        String fabricante,

        @NotNull @PositiveOrZero
        BigDecimal valorAquisicao,

        @NotNull
        LocalDate dataCompra,

        LocalDate dataUltimaManutencao,

        @NotNull
        SituacaoEquipamento situacaoEquipamento,

        @NotNull
        Boolean exigeCalibracao
) {}