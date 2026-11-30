package br.edu.ifpb.caveresearch.dto.expedicao;

import br.edu.ifpb.caveresearch.model.enums.SituacaoExpedicao;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Schema(description = "Filtros opcionais para consulta dinamica de expedicoes com Criteria API")
public record ExpedicaoFiltroRequest(
    @Schema(description = "Filtra por parte do titulo da expedicao (case-insensitive)", example = "Grupo")
    String titulo,

    @Schema(description = "Filtra pela situacao da expedicao", example = "CONCLUIDA")
    SituacaoExpedicao situacao,

    @Schema(description = "Filtra pelo ID da caverna vinculada", example = "1")
    Long idCaverna,

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Schema(description = "Filtra expedicoes com inicio previsto a partir desta data/hora", example = "2026-01-01T00:00:00")
    LocalDateTime inicioAPartirDe
) {
}
