package br.edu.ifpb.caveresearch.dto.amostra;

import br.edu.ifpb.caveresearch.model.enums.CategoriaAmostra;
import br.edu.ifpb.caveresearch.model.enums.CondicaoConservacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AmostraResponse(
        Long idAmostra,
        String codigoCampo,
        BigDecimal massaOuVolume,
        String unidadeMedida,
        LocalDate dataAcondicionamento,
        CategoriaAmostra categoria,
        CondicaoConservacao condicaoConservacao,
        boolean materialPerigoso,
        String observacoes,
        Long idColeta
) {
}