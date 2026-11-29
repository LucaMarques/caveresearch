package br.edu.ifpb.caveresearch.security;

import java.time.Instant;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacaoService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final JwtEncoder encoder;

    public AutenticacaoService(UsuarioRepository usuarios, PasswordEncoder senhas, JwtEncoder encoder) {
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public TokenResponse autenticar(String login, String senha) {
        Usuario usuario = usuarios.findByLogin(login)
                .filter(Usuario::isAtivo)
                .filter(u -> senhas.matches(senha, u.getSenha()))
                .orElseThrow(() -> new BadCredentialsException("Credenciais invalidas"));
        Instant agora = Instant.now();
        long duracao = 3600;
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("caveresearch")
                .subject(usuario.getLogin())
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(duracao))
                .claim("perfil", usuario.getPerfil().name())
                .claim("tokenVersion", usuario.getTokenVersion())
                .build();

        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", duracao);
    }
}
