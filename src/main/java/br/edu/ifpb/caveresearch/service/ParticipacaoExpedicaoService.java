package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.participacao.ParticipacaoExpedicaoRequest;
import br.edu.ifpb.caveresearch.dto.participacao.ParticipacaoExpedicaoResponse;
import br.edu.ifpb.caveresearch.exception.ConflictException;
import br.edu.ifpb.caveresearch.exception.InvalidDataException;
import br.edu.ifpb.caveresearch.exception.ResourceNotFoundException;
import br.edu.ifpb.caveresearch.mapper.ParticipacaoExpedicaoMapper;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import br.edu.ifpb.caveresearch.model.entity.ParticipacaoExpedicao;
import br.edu.ifpb.caveresearch.model.entity.Pessoa;
import br.edu.ifpb.caveresearch.repository.spring.ExpedicaoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ParticipacaoExpedicaoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.PessoaJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class ParticipacaoExpedicaoService {

  private final ParticipacaoExpedicaoJpaRepository repository;
  private final ExpedicaoJpaRepository expedicaoRepository;
  private final PessoaJpaRepository pessoaRepository;
  private final ParticipacaoExpedicaoMapper mapper;

  public ParticipacaoExpedicaoService(
      ParticipacaoExpedicaoJpaRepository repository,
      ExpedicaoJpaRepository expedicaoRepository,
      PessoaJpaRepository pessoaRepository,
      ParticipacaoExpedicaoMapper mapper
  ) {
    this.repository = repository;
    this.expedicaoRepository = expedicaoRepository;
    this.pessoaRepository = pessoaRepository;
    this.mapper = mapper;
  }

  @Transactional
  public ParticipacaoExpedicaoResponse cadastrar(ParticipacaoExpedicaoRequest dto) {
    Expedicao expedicao = expedicaoRepository.findByIdForUpdate(dto.idExpedicao())
        .orElseThrow(() -> new ResourceNotFoundException("Expedição não encontrada: " + dto.idExpedicao()));
    Pessoa pessoa = encontrarPessoa(dto.idPessoa());

    if (!pessoa.isSituacaoAtiva()) {
      throw new InvalidDataException("Não é possível vincular uma pessoa inativa à expedição");
    }

    if (repository.existsByExpedicaoIdExpedicaoAndPessoaIdPessoa(dto.idExpedicao(), dto.idPessoa())) {
      throw new ConflictException("Esta pessoa já está cadastrada nesta expedição");
    }

    long inscritos = repository.countByExpedicaoIdExpedicao(dto.idExpedicao());
    if (inscritos >= expedicao.getQuantidadeMaximaParticipantes()) {
      throw new ConflictException("A expedição já atingiu a quantidade máxima de participantes ("
          + expedicao.getQuantidadeMaximaParticipantes() + ")");
    }

    ParticipacaoExpedicao participacao = new ParticipacaoExpedicao();
    mapper.atualizarEntidade(dto, participacao);
    expedicao.addParticipacao(participacao);
    pessoa.addParticipacao(participacao);

    return mapper.toDTO(repository.saveAndFlush(participacao));
  }

  @Transactional(readOnly = true)
  public Page<ParticipacaoExpedicaoResponse> listar(Pageable pageable) {
    return repository.findAll(pageable).map(mapper::toDTO);
  }

  @Transactional(readOnly = true)
  public ParticipacaoExpedicaoResponse buscarPorId(Long id) {
    ParticipacaoExpedicao participacao = repository.findComAssociacoesByIdParticipacaoExpedicao(id)
        .orElseThrow(() -> new ResourceNotFoundException("Participação em expedição não encontrada: " + id));
    return mapper.toDTO(participacao);
  }

  @Transactional
  public ParticipacaoExpedicaoResponse atualizar(Long id, ParticipacaoExpedicaoRequest dto) {
    ParticipacaoExpedicao participacao = encontrar(id);

    encontrarExpedicao(dto.idExpedicao());
    encontrarPessoa(dto.idPessoa());

    if (!Objects.equals(participacao.getExpedicao().getIdExpedicao(), dto.idExpedicao())
        || !Objects.equals(participacao.getPessoa().getIdPessoa(), dto.idPessoa())) {
      throw new ConflictException("Não é permitido alterar a expedição ou a pessoa de uma participação existente");
    }

    mapper.atualizarEntidade(dto, participacao);
    return mapper.toDTO(repository.saveAndFlush(participacao));
  }

  @Transactional
  public void excluir(Long id) {
    ParticipacaoExpedicao participacao = encontrar(id);
    participacao.getExpedicao().getParticipacoes().remove(participacao);
    participacao.getPessoa().getParticipacoes().remove(participacao);
    repository.delete(participacao);
    repository.flush();
  }

  private ParticipacaoExpedicao encontrar(Long id) {
    return repository.findComAssociacoesByIdParticipacaoExpedicao(id)
        .orElseThrow(() -> new ResourceNotFoundException("Participação em expedição não encontrada: " + id));
  }

  private Expedicao encontrarExpedicao(Long id) {
    return expedicaoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Expedição não encontrada: " + id));
  }

  private Pessoa encontrarPessoa(Long id) {
    return pessoaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada: " + id));
  }
}
