
package br.edu.ifpb.caveresearch.dto.amostra;

import br.edu.ifpb.caveresearch.model.enums.CategoriaAmostra;
import br.edu.ifpb.caveresearch.model.enums.CondicaoConservacao;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AmostraRequest(
        @NotBlank(message = "O código de campo é obrigatório")
        @Size(max = 50)
        String codigoCampo,

        @NotNull(message = "A massa ou volume é obrigatória")
        @Positive(message = "A massa ou volume deve ser maior que zero")
        @Digits(integer = 7, fraction = 3)
        BigDecimal massaOuVolume,

        @NotBlank(message = "A unidade de medida é obrigatória")
        @Size(max = 20)
        String unidadeMedida,

        @NotNull(message = "A data de acondicionamento é obrigatória")
        LocalDate dataAcondicionamento,

        @NotNull(message = "A categoria é obrigatória")
        CategoriaAmostra categoria,

        @NotNull(message = "A condição de conservação é obrigatória")
        CondicaoConservacao condicaoConservacao,

        @NotNull(message = "Informe se o material é perigoso")
        Boolean materialPerigoso,

        @Size(max = 500, message = "As observações devem ter até 500 caracteres")
        String observacoes,

        @NotNull(message = "A coleta científica é obrigatória")
        @Positive(message = "O ID da coleta deve ser positivo")
        Long idColeta
) {
}
