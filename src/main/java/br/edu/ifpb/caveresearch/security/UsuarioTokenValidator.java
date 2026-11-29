package br.edu.ifpb.caveresearch.security;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class UsuarioTokenValidator implements OAuth2TokenValidator<Jwt> {
    private final UsuarioRepository repository;

    public UsuarioTokenValidator(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt){
        Object versao = jwt.getClaims().get("tokenVersion");

        boolean valido = repository.findByLogin(jwt.getSubject())
                .filter(Usuario::isAtivo)
                .filter(usuario -> usuario.getPerfil().name().equals(jwt.getClaimAsString("perfil")))
                .filter(usuario ->
                        versao instanceof Number numero && numero.longValue() == usuario.getTokenVersion())
                .isPresent();

        if(!valido) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Token não é mais válido", null)
            );
        }

        return OAuth2TokenValidatorResult.success();
    }
}
