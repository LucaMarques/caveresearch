package br.edu.ifpb.caveresearch.security;

import br.edu.ifpb.caveresearch.dto.usuario.PerfilRequest;
import br.edu.ifpb.caveresearch.dto.usuario.StatusRequest;
import br.edu.ifpb.caveresearch.dto.usuario.UsuarioRequest;
import br.edu.ifpb.caveresearch.dto.usuario.UsuarioResponse;
import br.edu.ifpb.caveresearch.exception.ConflictException;
import br.edu.ifpb.caveresearch.exception.InvalidDataException;
import br.edu.ifpb.caveresearch.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest request) {
        if (repository.existsByLogin(request.login())) {
            throw new ConflictException("Login já cadsatrado");
        }

        if (request.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidDataException("A senha deve possuir no máximo 72 bytes");
        }

        Usuario usuario = new Usuario(
                request.login(),
                encoder.encode(request.senha()),
                request.perfil()
        );

        return toDTO(repository.save(usuario));
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return toDTO(encontrar(id));
    }

    @Transactional
    public UsuarioResponse alterarPerfil(Long id, PerfilRequest request) {
        Usuario usuario = encontrar(id);
        usuario.setPerfil(request.perfil());
        return toDTO(repository.save(usuario));
    }

    @Transactional
    public UsuarioResponse alterarStatus(Long id, StatusRequest dto) {

        Usuario usuario = encontrar(id);

        usuario.setAtivo(dto.ativo());

        return toDTO(repository.save(usuario));
    }

    private Usuario encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado: " + id
                ));
    }

    private UsuarioResponse toDTO(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getPerfil(),
                usuario.isAtivo()
        );
    }
}
