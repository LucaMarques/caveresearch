package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.caverna.CavernaRequest;
import br.edu.ifpb.caveresearch.dto.caverna.CavernaResponse;
import br.edu.ifpb.caveresearch.mapper.CavernaMapper;
import br.edu.ifpb.caveresearch.model.entity.Caverna;
import br.edu.ifpb.caveresearch.repository.spring.CavernaJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CavernaService {
    private final CavernaJpaRepository repository;
    private final CavernaMapper mapper;

    public CavernaService(CavernaJpaRepository repository, CavernaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public CavernaResponse cadastrar(CavernaRequest request) {
        return mapper.paraResponse(repository.saveAndFlush(mapper.criar(request)));
    }

    @Transactional(readOnly = true)
    public Page<CavernaResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::paraResponse);
    }

    @Transactional(readOnly = true)
    public CavernaResponse buscar(Long id) {
        return mapper.paraResponse(encontrar(id));
    }

    @Transactional
    public CavernaResponse atualizar(Long id, CavernaRequest request) {
        Caverna caverna = encontrar(id);
        mapper.atualizar(request, caverna);
        return mapper.paraResponse(repository.saveAndFlush(caverna));
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(encontrar(id));
        repository.flush();
    }

    private Caverna encontrar(Long id) {
        // TODO [3]: Integrar a excecao de recurso inexistente ao tratamento global de erros.
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Caverna nao encontrada"));
    }
}
