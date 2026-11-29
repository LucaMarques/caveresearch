package br.edu.ifpb.caveresearch.dto.usuario;

import br.edu.ifpb.caveresearch.security.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank
        @Size(max = 100)
        String login,

        @NotBlank
        @Size(min = 12, max = 72)
        String senha,

        @NotNull
        Perfil perfil
) {
}
