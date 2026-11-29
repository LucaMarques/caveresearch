package br.edu.ifpb.caveresearch.security;

// TODO [3]: Implementar gerenciamento de usuarios e perfis para administradores.

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);
    long countByPerfilAndAtivoTrue(Perfil perfil);
}
