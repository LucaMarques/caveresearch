package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.coleta.ColetaCientificaRequest;
import br.edu.ifpb.caveresearch.dto.coleta.ColetaCientificaResponse;
import br.edu.ifpb.caveresearch.exception.ConflictException;
import br.edu.ifpb.caveresearch.exception.ResourceNotFoundException;
import br.edu.ifpb.caveresearch.mapper.ColetaCientificaMapper;
import br.edu.ifpb.caveresearch.model.entity.ColetaCientifica;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import br.edu.ifpb.caveresearch.model.entity.Pesquisador;
import br.edu.ifpb.caveresearch.model.entity.SetorPesquisa;
import br.edu.ifpb.caveresearch.repository.spring.ColetaCientificaJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ExpedicaoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.PesquisadorJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.SetorPesquisaJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class ColetaCientificaService {
    private final ColetaCientificaJpaRepository repository;
    private final PesquisadorJpaRepository pesquisadorRepository;
    private final SetorPesquisaJpaRepository setorRepository;
    private final ExpedicaoJpaRepository expedicaoRepository;
    private final ColetaCientificaMapper mapper;

    public ColetaCientificaService(
            ColetaCientificaJpaRepository repository,
            ColetaCientificaMapper mapper,
            PesquisadorJpaRepository pesquisadorRepository,
            SetorPesquisaJpaRepository setorRepository,
            ExpedicaoJpaRepository expedicaoRepository
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.pesquisadorRepository = pesquisadorRepository;
        this.setorRepository = setorRepository;
        this.expedicaoRepository = expedicaoRepository;
    }

    @Transactional
    public ColetaCientificaResponse cadastrar(ColetaCientificaRequest dto) {
        ColetaCientifica coleta = mapper.toEntity(dto);
        coleta.setIdColeta(null);
        associarRelacionamentos(coleta, dto);
        return mapper.toDTO(repository.save(coleta));
    }

    @Transactional(readOnly = true)
    public Page<ColetaCientificaResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public ColetaCientificaResponse buscarPorId(Long id) {
        return mapper.toDTO(encontrar(id));
    }

    @Transactional
    public ColetaCientificaResponse atualizar(Long id, ColetaCientificaRequest dto) {
        ColetaCientifica coleta = encontrar(id);

        coleta.setDataHoraColeta(dto.dataHoraColeta());
        coleta.setMetodoEmpregado(dto.metodoEmpregado());
        coleta.setDescricaoPonto(dto.descricaoPonto());
        coleta.setTemperatura(dto.temperatura());
        coleta.setUmidadeRelativa(dto.umidadeRelativa());
        coleta.setProfundidade(dto.profundidade());
        coleta.setObservacoes(dto.observacoes());
        coleta.setSituacaoDeValidacao(dto.situacaoDeValidacao());

        associarRelacionamentos(coleta, dto);

        return mapper.toDTO(repository.save(coleta));
    }

    @Transactional
    public void excluir(Long id) {
        ColetaCientifica coleta = encontrar(id);
        if (!coleta.getAmostras().isEmpty()) {
            throw new ConflictException("A coleta possui amostras associadas");
        }
        repository.delete(coleta);
    }

    private ColetaCientifica encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coleta científica não encontrada: " + id));
    }

    private Pesquisador encontrarPesquisador(Long id) {
        return pesquisadorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pesquisador não encontrado: " + id));
    }

    private SetorPesquisa encontrarSetor(Long id) {
        return setorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Setor de pesquisa não encontrado: " + id));
    }

    private Expedicao encontrarExpedicao(Long id) {
        return expedicaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expedição não encontrada: " + id));
    }

    private void associarRelacionamentos(ColetaCientifica coleta, ColetaCientificaRequest dto) {
        coleta.setPesquisadorResponsavel(encontrarPesquisador(dto.idPesquisador()));
        coleta.setSetor(encontrarSetor(dto.idSetor()));
        coleta.setExpedicao(encontrarExpedicao(dto.idExpedicao()));
    }
}
