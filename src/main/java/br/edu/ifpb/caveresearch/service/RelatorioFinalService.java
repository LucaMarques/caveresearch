package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.relatorio.RelatorioFinalRequest;
import br.edu.ifpb.caveresearch.dto.relatorio.RelatorioFinalResponse;
import br.edu.ifpb.caveresearch.mapper.RelatorioFinalMapper;
import br.edu.ifpb.caveresearch.model.entity.RelatorioFinal;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import br.edu.ifpb.caveresearch.repository.spring.RelatorioFinalJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ExpedicaoJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RelatorioFinalService {
    private final RelatorioFinalJpaRepository repository;
    private final ExpedicaoJpaRepository expedicoes;
    private final RelatorioFinalMapper mapper;

    public RelatorioFinalService(RelatorioFinalJpaRepository repository, ExpedicaoJpaRepository expedicoes, RelatorioFinalMapper mapper) {
        this.repository = repository;
        this.expedicoes = expedicoes;
        this.mapper = mapper;
    }

    @Transactional
    public RelatorioFinalResponse cadastrar(RelatorioFinalRequest request) {
        Expedicao expedicao = expedicoes.findById(request.getIdExpedicao()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Expedicao nao encontrada"));
        if (repository.existsByExpedicaoIdExpedicao(request.getIdExpedicao())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Expedicao ja possui relatorio final");
        }
        RelatorioFinal entidade = new RelatorioFinal();
        mapper.atualizar(request, entidade);
        expedicao.addRelatorioFinal(entidade);
        return mapper.paraResponse(repository.saveAndFlush(entidade));
    }

    @Transactional(readOnly = true)
    public Page<RelatorioFinalResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::paraResponse);
    }

    @Transactional(readOnly = true)
    public RelatorioFinalResponse buscar(Long id) { return mapper.paraResponse(encontrar(id)); }

    @Transactional
    public RelatorioFinalResponse atualizar(Long id, RelatorioFinalRequest request) {
        RelatorioFinal entidade = encontrar(id);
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
        RelatorioFinal entidade = encontrar(id);
        entidade.setArquivoCompleto(arquivo);
        repository.saveAndFlush(entidade);
    }

    @Transactional(readOnly = true)
    public byte[] buscarArquivo(Long id) {
        byte[] arquivo = encontrar(id).getArquivoCompleto();
        if (arquivo == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Arquivo nao encontrado");
        return arquivo;
    }

    private RelatorioFinal encontrar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Relatorio final nao encontrado"));
    }
}
