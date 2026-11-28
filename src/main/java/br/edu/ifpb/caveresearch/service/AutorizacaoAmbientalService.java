package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.autorizacao.AutorizacaoAmbientalRequest;
import br.edu.ifpb.caveresearch.dto.autorizacao.AutorizacaoAmbientalResponse;
import br.edu.ifpb.caveresearch.mapper.AutorizacaoAmbientalMapper;
import br.edu.ifpb.caveresearch.model.entity.AutorizacaoAmbiental;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import br.edu.ifpb.caveresearch.repository.spring.AutorizacaoAmbientalJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ExpedicaoJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AutorizacaoAmbientalService {
    private final AutorizacaoAmbientalJpaRepository repository;
    private final ExpedicaoJpaRepository expedicoes;
    private final AutorizacaoAmbientalMapper mapper;

    public AutorizacaoAmbientalService(AutorizacaoAmbientalJpaRepository repository, ExpedicaoJpaRepository expedicoes, AutorizacaoAmbientalMapper mapper) {
        this.repository = repository;
        this.expedicoes = expedicoes;
        this.mapper = mapper;
    }

    @Transactional
    public AutorizacaoAmbientalResponse cadastrar(AutorizacaoAmbientalRequest request) {
        if (request.getDataValidade().isBefore(request.getDataEmissao())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validade anterior a emissao");
        }
        Expedicao expedicao = expedicoes.findById(request.getIdExpedicao()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Expedicao nao encontrada"));
        if (repository.existsByExpedicaoIdExpedicao(request.getIdExpedicao())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Expedicao ja possui autorizacao ambiental");
        }
        AutorizacaoAmbiental entidade = new AutorizacaoAmbiental();
        mapper.atualizar(request, entidade);
        expedicao.addAutorizacaoAmbiental(entidade);
        return mapper.paraResponse(repository.saveAndFlush(entidade));
    }

    @Transactional(readOnly = true)
    public Page<AutorizacaoAmbientalResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::paraResponse);
    }

    @Transactional(readOnly = true)
    public AutorizacaoAmbientalResponse buscar(Long id) { return mapper.paraResponse(encontrar(id)); }

    @Transactional
    public AutorizacaoAmbientalResponse atualizar(Long id, AutorizacaoAmbientalRequest request) {
        if (request.getDataValidade().isBefore(request.getDataEmissao())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validade anterior a emissao");
        }
        AutorizacaoAmbiental entidade = encontrar(id);
        if (!entidade.getExpedicao().getIdExpedicao().equals(request.getIdExpedicao())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nao e permitido alterar a expedicao vinculada");
        }
        mapper.atualizar(request, entidade);
        return mapper.paraResponse(repository.saveAndFlush(entidade));
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(encontrar(id));
        repository.flush();
    }

    @Transactional
    public void salvarArquivo(Long id, byte[] arquivo) {
        AutorizacaoAmbiental entidade = encontrar(id);
        entidade.setArquivoPdfAssinado(arquivo);
        repository.saveAndFlush(entidade);
    }

    @Transactional(readOnly = true)
    public byte[] buscarArquivo(Long id) {
        byte[] arquivo = encontrar(id).getArquivoPdfAssinado();
        if (arquivo == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Arquivo nao encontrado");
        return arquivo;
    }

    private AutorizacaoAmbiental encontrar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Autorizacao ambiental nao encontrado"));
    }
}
