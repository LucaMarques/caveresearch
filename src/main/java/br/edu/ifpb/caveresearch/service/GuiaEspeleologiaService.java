package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.guia.GuiaEspeleologiaRequest;
import br.edu.ifpb.caveresearch.dto.guia.GuiaEspeleologiaResponse;
import br.edu.ifpb.caveresearch.exception.ConflictException;
import br.edu.ifpb.caveresearch.exception.InvalidDataException;
import br.edu.ifpb.caveresearch.exception.ResourceNotFoundException;
import br.edu.ifpb.caveresearch.mapper.GuiaEspeleologiaMapper;
import br.edu.ifpb.caveresearch.model.entity.GuiaEspeleologia;
import br.edu.ifpb.caveresearch.repository.spring.GuiaEspeleologiaJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.MovimentacaoEquipamentoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ParticipacaoExpedicaoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.PessoaJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GuiaEspeleologiaService {

  private final GuiaEspeleologiaJpaRepository repository;
  private final PessoaJpaRepository pessoaRepository;
  private final ParticipacaoExpedicaoJpaRepository participacaoRepository;
  private final MovimentacaoEquipamentoJpaRepository movimentacaoRepository;
  private final GuiaEspeleologiaMapper mapper;

  public GuiaEspeleologiaService(
      GuiaEspeleologiaJpaRepository repository,
      PessoaJpaRepository pessoaRepository,
      ParticipacaoExpedicaoJpaRepository participacaoRepository,
      MovimentacaoEquipamentoJpaRepository movimentacaoRepository,
      GuiaEspeleologiaMapper mapper
  ) {
    this.repository = repository;
    this.pessoaRepository = pessoaRepository;
    this.participacaoRepository = participacaoRepository;
    this.movimentacaoRepository = movimentacaoRepository;
    this.mapper = mapper;
  }

  @Transactional
  public GuiaEspeleologiaResponse cadastrar(GuiaEspeleologiaRequest dto) {
    validarDatas(dto);

    if (pessoaRepository.existsByCpf(dto.cpf())) {
      throw new ConflictException("CPF já cadastrado: " + dto.cpf());
    }
    if (repository.existsByNumeroCredencial(dto.numeroCredencial())) {
      throw new ConflictException("Número de credencial já cadastrado: " + dto.numeroCredencial());
    }

    GuiaEspeleologia guia = new GuiaEspeleologia();
    mapper.atualizarEntidade(dto, guia);

    return mapper.toDTO(repository.saveAndFlush(guia));
  }

  @Transactional(readOnly = true)
  public Page<GuiaEspeleologiaResponse> listar(Pageable pageable) {
    return repository.findAll(pageable).map(mapper::toDTO);
  }

  @Transactional(readOnly = true)
  public GuiaEspeleologiaResponse buscarPorId(Long id) {
    return mapper.toDTO(encontrar(id));
  }

  @Transactional
  public GuiaEspeleologiaResponse atualizar(Long id, GuiaEspeleologiaRequest dto) {
    GuiaEspeleologia guia = encontrar(id);
    validarDatas(dto);

    if (pessoaRepository.existsByCpfAndIdPessoaNot(dto.cpf(), id)) {
      throw new ConflictException("CPF já utilizado por outra pessoa");
    }
    if (repository.existsByNumeroCredencialAndIdPessoaNot(dto.numeroCredencial(), id)) {
      throw new ConflictException("Número de credencial já utilizado por outro guia");
    }

    mapper.atualizarEntidade(dto, guia);
    return mapper.toDTO(repository.saveAndFlush(guia));
  }

  @Transactional
  public void excluir(Long id) {
    GuiaEspeleologia guia = encontrar(id);

    if (participacaoRepository.existsByPessoaIdPessoa(id)) {
      throw new ConflictException("Não é possível excluir o guia pois possui participações em expedições vinculadas");
    }
    if (movimentacaoRepository.existsByPessoaResponsavelIdPessoa(id)) {
      throw new ConflictException("Não é possível excluir o guia pois possui movimentações de equipamentos vinculadas");
    }

    repository.delete(guia);
    repository.flush();
  }

  private void validarDatas(GuiaEspeleologiaRequest dto) {
    if (!dto.dataValidadeCertificacao().isAfter(dto.dataNascimento())) {
      throw new InvalidDataException("A data de validade da certificação deve ser posterior à data de nascimento");
    }
  }

  private GuiaEspeleologia encontrar(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Guia de espeleologia não encontrado: " + id));
  }
}
