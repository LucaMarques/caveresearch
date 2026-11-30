package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.plano.PlanoSegurancaRequest;
import br.edu.ifpb.caveresearch.dto.plano.PlanoSegurancaResponse;
import br.edu.ifpb.caveresearch.mapper.PlanoSegurancaMapper;
import br.edu.ifpb.caveresearch.model.entity.PlanoSeguranca;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import br.edu.ifpb.caveresearch.repository.spring.PlanoSegurancaJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ExpedicaoJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PlanoSegurancaService {
    private final PlanoSegurancaJpaRepository repository;
    private final ExpedicaoJpaRepository expedicoes;
    private final PlanoSegurancaMapper mapper;

    public PlanoSegurancaService(PlanoSegurancaJpaRepository repository, ExpedicaoJpaRepository expedicoes, PlanoSegurancaMapper mapper) {
        this.repository = repository;
        this.expedicoes = expedicoes;
        this.mapper = mapper;
    }

    @Transactional
    public PlanoSegurancaResponse cadastrar(PlanoSegurancaRequest request) {
        Expedicao expedicao = expedicoes.findById(request.getIdExpedicao()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Expedicao nao encontrada"));
        if (repository.existsByExpedicaoIdExpedicao(request.getIdExpedicao())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Expedicao ja possui plano de seguranca");
        }
        PlanoSeguranca entidade = new PlanoSeguranca();
        mapper.atualizar(request, entidade);
        expedicao.addPlanoSeguranca(entidade);
        return mapper.paraResponse(repository.saveAndFlush(entidade));
    }

    @Transactional(readOnly = true)
    public Page<PlanoSegurancaResponse> listar(Pageable pageable) {
        return repository.listarResumos(pageable);
    }

    @Transactional(readOnly = true)
    public PlanoSegurancaResponse buscar(Long id) { return mapper.paraResponse(encontrar(id)); }

    @Transactional
    public PlanoSegurancaResponse atualizar(Long id, PlanoSegurancaRequest request) {
        PlanoSeguranca entidade = encontrar(id);
        if (!entidade.getExpedicao().getIdExpedicao().equals(request.getIdExpedicao())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nao e permitido alterar a expedicao vinculada");
        }
        mapper.atualizar(request, entidade);
        return mapper.paraResponse(repository.saveAndFlush(entidade));
    }

    @Transactional
    public void excluir(Long id) {
        PlanoSeguranca entidade = encontrar(id);
        if (entidade.getExpedicao() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Plano de seguranca e obrigatorio para a expedicao vinculada e so pode ser removido junto com ela");
        }
        repository.delete(entidade);
        repository.flush();
    }

    @Transactional
    public void salvarArquivo(Long id, byte[] arquivo) {
        PlanoSeguranca entidade = encontrar(id);
        entidade.setMapaRota(arquivo);
        repository.saveAndFlush(entidade);
    }

    @Transactional(readOnly = true)
    public byte[] buscarArquivo(Long id) {
        byte[] arquivo = encontrar(id).getMapaRota();
        if (arquivo == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Arquivo nao encontrado");
        return arquivo;
    }

    private PlanoSeguranca encontrar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Plano de seguranca nao encontrado"));
    }
}
