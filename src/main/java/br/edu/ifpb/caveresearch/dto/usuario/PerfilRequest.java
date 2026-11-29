package br.edu.ifpb.caveresearch.dto.usuario;

import br.edu.ifpb.caveresearch.security.Perfil;
import jakarta.validation.constraints.NotNull;

public record  PerfilRequest(
        @NotNull Perfil perfil
) {
}
