package br.edu.ifpb.caveresearch.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UsuarioInicialConfig {
    @Bean
    ApplicationRunner usuarioInicial(UsuarioRepository usuarios, PasswordEncoder encoder,
            @Value("${app.admin.login:}") String login, @Value("${app.admin.senha:}") String senha) {
        return args -> {
            if (login.isBlank() && senha.isBlank()) return;
            if (login.isBlank() || senha.length() < 12 || senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
                throw new IllegalStateException("Configure login e senha inicial de 12 a 72 bytes");
            }
            if (usuarios.count() == 0) {
                usuarios.save(new Usuario(login, encoder.encode(senha), Perfil.ADMINISTRADOR));
            }
        };
    }
}
