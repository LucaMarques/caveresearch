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
import java.util.List;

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
            throw new ConflictException("Login já cadastrado");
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
        List<Usuario> administradores = repository.findByPerfilAndAtivoTrueOrderByIdAsc(Perfil.ADMINISTRADOR);
        Usuario usuario = encontrar(id);

        if (request.perfil() != Perfil.ADMINISTRADOR) {
            validarUltimoAdministrador(usuario, administradores);
        }

        usuario.setPerfil(request.perfil());

        return toDTO(repository.save(usuario));
    }

    @Transactional
    public UsuarioResponse alterarStatus(Long id, StatusRequest dto) {
        List<Usuario> administradores = repository.findByPerfilAndAtivoTrueOrderByIdAsc(Perfil.ADMINISTRADOR);
        Usuario usuario = encontrar(id);

        if (!dto.ativo()) {
            validarUltimoAdministrador(usuario, administradores);
        }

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

    private void validarUltimoAdministrador(Usuario usuario, List<Usuario> administradores) {
        if (usuario.isAtivo()
                && usuario.getPerfil() == Perfil.ADMINISTRADOR
                && administradores.size() <= 1) {

            throw new ConflictException(
                    "Não é permitido desativar ou alterar o perfil " + "do último administrador ativo"
            );
        }
    }
}
