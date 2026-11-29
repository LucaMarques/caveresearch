package br.edu.ifpb.caveresearch.dto.usuario;

import br.edu.ifpb.caveresearch.security.Perfil;

public record UsuarioResponse(
        Long id,
        String login,
        Perfil perfil,
        boolean ativo
) {
}
