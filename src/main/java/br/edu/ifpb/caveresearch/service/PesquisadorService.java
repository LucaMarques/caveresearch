package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.pesquisador.PesquisadorRequest;
import br.edu.ifpb.caveresearch.dto.pesquisador.PesquisadorResponse;
import br.edu.ifpb.caveresearch.exception.ConflictException;
import br.edu.ifpb.caveresearch.exception.ResourceNotFoundException;
import br.edu.ifpb.caveresearch.mapper.PesquisadorMapper;
import br.edu.ifpb.caveresearch.model.entity.Pesquisador;
import br.edu.ifpb.caveresearch.repository.spring.ColetaCientificaJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.MovimentacaoEquipamentoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ParticipacaoExpedicaoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.PesquisadorJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.PessoaJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PesquisadorService {

  private final PesquisadorJpaRepository repository;
  private final PessoaJpaRepository pessoaRepository;
  private final ParticipacaoExpedicaoJpaRepository participacaoRepository;
  private final MovimentacaoEquipamentoJpaRepository movimentacaoRepository;
  private final ColetaCientificaJpaRepository coletaRepository;
  private final PesquisadorMapper mapper;

  public PesquisadorService(
      PesquisadorJpaRepository repository,
      PessoaJpaRepository pessoaRepository,
      ParticipacaoExpedicaoJpaRepository participacaoRepository,
      MovimentacaoEquipamentoJpaRepository movimentacaoRepository,
      ColetaCientificaJpaRepository coletaRepository,
      PesquisadorMapper mapper
  ) {
    this.repository = repository;
    this.pessoaRepository = pessoaRepository;
    this.participacaoRepository = participacaoRepository;
    this.movimentacaoRepository = movimentacaoRepository;
    this.coletaRepository = coletaRepository;
    this.mapper = mapper;
  }

  @Transactional
  public PesquisadorResponse cadastrar(PesquisadorRequest dto) {
    if (pessoaRepository.existsByCpf(dto.cpf())) {
      throw new ConflictException("CPF já cadastrado: " + dto.cpf());
    }
    if (repository.existsByRegistroInstitucional(dto.registroInstitucional())) {
      throw new ConflictException("Registro institucional já cadastrado: " + dto.registroInstitucional());
    }

    Pesquisador pesquisador = new Pesquisador();
    mapper.atualizarEntidade(dto, pesquisador);

    return mapper.toDTO(repository.saveAndFlush(pesquisador));
  }

  @Transactional(readOnly = true)
  public Page<PesquisadorResponse> listar(Pageable pageable) {
    return repository.findAll(pageable).map(mapper::toDTO);
  }

  @Transactional(readOnly = true)
  public PesquisadorResponse buscarPorId(Long id) {
    return mapper.toDTO(encontrar(id));
  }

  @Transactional
  public PesquisadorResponse atualizar(Long id, PesquisadorRequest dto) {
    Pesquisador pesquisador = encontrar(id);

    if (pessoaRepository.existsByCpfAndIdPessoaNot(dto.cpf(), id)) {
      throw new ConflictException("CPF já utilizado por outra pessoa");
    }
    if (repository.existsByRegistroInstitucionalAndIdPessoaNot(dto.registroInstitucional(), id)) {
      throw new ConflictException("Registro institucional já utilizado por outro pesquisador");
    }

    mapper.atualizarEntidade(dto, pesquisador);
    return mapper.toDTO(repository.saveAndFlush(pesquisador));
  }

  @Transactional
  public void excluir(Long id) {
    Pesquisador pesquisador = encontrar(id);

    if (participacaoRepository.existsByPessoaIdPessoa(id)) {
      throw new ConflictException("Não é possível excluir o pesquisador pois possui participações em expedições vinculadas");
    }
    if (coletaRepository.existsByPesquisadorResponsavelIdPessoa(id)) {
      throw new ConflictException("Não é possível excluir o pesquisador pois possui coletas científicas vinculadas");
    }
    if (movimentacaoRepository.existsByPessoaResponsavelIdPessoa(id)) {
      throw new ConflictException("Não é possível excluir o pesquisador pois possui movimentações de equipamentos vinculadas");
    }

    repository.delete(pesquisador);
    repository.flush();
  }

  private Pesquisador encontrar(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Pesquisador não encontrado: " + id));
  }
}
