package br.edu.ifpb.caveresearch.dto.usuario;

import br.edu.ifpb.caveresearch.security.Perfil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank
        @Size(max = 100)
        @Schema(description = "Login unico do usuario", example = "pesquisador")
        String login,

        @NotBlank
        @Size(min = 12, max = 72)
        @Schema(description = "Senha com pelo menos 12 caracteres e no maximo 72 bytes", accessMode = Schema.AccessMode.WRITE_ONLY)
        String senha,

        @NotNull
        @Schema(description = "Perfil de acesso do usuario", example = "PESQUISADOR")
        Perfil perfil
) {
}
