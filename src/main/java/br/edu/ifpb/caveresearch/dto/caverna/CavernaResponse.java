package br.edu.ifpb.caveresearch.dto.caverna;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CavernaResponse(Long idCaverna, String nomeOficial, String codigoAmbiental,
        String municipio, String unidadeFederativa, LocalizacaoResponse localizacao,
        BigDecimal altitude, BigDecimal extensaoConhecida, LocalDate dataUltimaInspecao,
        Boolean acessoPermitido) {
    public record LocalizacaoResponse(BigDecimal latitude, BigDecimal longitude, String datumGeodesico) { }
}
