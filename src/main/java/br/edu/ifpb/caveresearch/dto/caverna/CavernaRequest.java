package br.edu.ifpb.caveresearch.dto.caverna;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Dados para cadastro ou substituicao de uma caverna")
public class CavernaRequest {
    @NotBlank @Size(max = 150)
    @Schema(example = "Gruta do Cristal")
    private String nomeOficial;
    @NotBlank @Size(max = 41)
    @Schema(example = "PB-CR-0001")
    private String codigoAmbiental;
    @NotBlank @Size(max = 30)
    @Schema(example = "Joao Pessoa")
    private String municipio;
    @NotBlank @Pattern(regexp = "[A-Z]{2}")
    @Schema(example = "PB")
    private String unidadeFederativa;
    @NotNull @Valid
    private LocalizacaoRequest localizacao;
    @NotNull @Digits(integer = 6, fraction = 2)
    @Schema(example = "220.50")
    private BigDecimal altitude;
    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 4)
    @Schema(example = "1450.2500")
    private BigDecimal extensaoConhecida;
    @PastOrPresent
    private LocalDate dataUltimaInspecao;
    @NotNull
    private Boolean acessoPermitido;
}
