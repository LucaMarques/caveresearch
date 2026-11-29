package br.edu.ifpb.caveresearch.dto.usuario;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @NotNull Boolean ativo
) {
}
