package br.edu.ifpb.caveresearch.security;

// TODO [3]: Implementar gerenciamento de usuarios e perfis para administradores.

import java.util.Optional;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Usuario> findByPerfilAndAtivoTrueOrderByIdAsc(Perfil perfil);
}
