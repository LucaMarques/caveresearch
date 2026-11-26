package br.edu.ifpb.caveresearch.dto.caverna;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LocalizacaoRequest {
    @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") @Digits(integer = 3, fraction = 7)
    private BigDecimal latitude;
    @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") @Digits(integer = 3, fraction = 7)
    private BigDecimal longitude;
    @NotBlank @Size(max = 100)
    private String datumGeodesico;
}
