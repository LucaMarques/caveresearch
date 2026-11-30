package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoFiltroRequest;
import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoRequest;
import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoResponse;
import br.edu.ifpb.caveresearch.exception.ConflictException;
import br.edu.ifpb.caveresearch.exception.InvalidDataException;
import br.edu.ifpb.caveresearch.exception.ResourceNotFoundException;
import br.edu.ifpb.caveresearch.mapper.ExpedicaoMapper;
import br.edu.ifpb.caveresearch.model.entity.Caverna;
import br.edu.ifpb.caveresearch.model.entity.ColetaCientifica;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import br.edu.ifpb.caveresearch.model.entity.ParticipacaoExpedicao;
import br.edu.ifpb.caveresearch.model.entity.PlanoSeguranca;
import br.edu.ifpb.caveresearch.model.entity.SetorPesquisa;
import br.edu.ifpb.caveresearch.repository.spring.CavernaJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ExpedicaoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.MovimentacaoEquipamentoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.SetorPesquisaJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class ExpedicaoService {

  private final ExpedicaoJpaRepository repository;
  private final CavernaJpaRepository cavernaRepository;
  private final SetorPesquisaJpaRepository setorRepository;
  private final MovimentacaoEquipamentoJpaRepository movimentacaoRepository;
  private final ExpedicaoMapper mapper;

  public ExpedicaoService(
      ExpedicaoJpaRepository repository,
      CavernaJpaRepository cavernaRepository,
      SetorPesquisaJpaRepository setorRepository,
      MovimentacaoEquipamentoJpaRepository movimentacaoRepository,
      ExpedicaoMapper mapper
  ) {
    this.repository = repository;
    this.cavernaRepository = cavernaRepository;
    this.setorRepository = setorRepository;
    this.movimentacaoRepository = movimentacaoRepository;
    this.mapper = mapper;
  }

  @Transactional
  public ExpedicaoResponse cadastrar(ExpedicaoRequest dto) {
    validarDatas(dto);

    if (repository.existsByCodigo(dto.codigo())) {
      throw new ConflictException("Código de expedição já cadastrado: " + dto.codigo());
    }

    Caverna caverna = encontrarCaverna(dto.idCaverna());
    List<SetorPesquisa> setores = validarECarregarSetores(dto.idsSetores(), caverna);

    Expedicao expedicao = new Expedicao();
    mapper.atualizarEntidade(dto, expedicao);
    caverna.addExpedicao(expedicao);

    setores.forEach(expedicao::addSetor);

    PlanoSeguranca plano = new PlanoSeguranca();
    mapper.atualizarPlano(dto.planoSeguranca(), plano);
    expedicao.addPlanoSeguranca(plano);

    return mapper.toDTO(repository.saveAndFlush(expedicao));
  }

  @Transactional(readOnly = true)
  public Page<ExpedicaoResponse> listar(Pageable pageable) {
    return repository.findAll(pageable).map(mapper::toDTO);
  }

  @Transactional(readOnly = true)
  public Page<ExpedicaoResponse> buscarComFiltros(ExpedicaoFiltroRequest filtro, Pageable pageable) {
    return repository.buscarComFiltros(filtro, pageable).map(mapper::toDTO);
  }

  @Transactional(readOnly = true)
  public ExpedicaoResponse buscarPorId(Long id) {
    Expedicao expedicao = repository.findComAssociacoesByIdExpedicao(id)
        .orElseThrow(() -> new ResourceNotFoundException("Expedição não encontrada: " + id));
    return mapper.toDTO(expedicao);
  }

  @Transactional
  public ExpedicaoResponse atualizar(Long id, ExpedicaoRequest dto) {
    Expedicao expedicao = repository.findByIdForUpdate(id)
        .orElseThrow(() -> new ResourceNotFoundException("Expedição não encontrada: " + id));
    validarDatas(dto);

    if (repository.existsByCodigoAndIdExpedicaoNot(dto.codigo(), id)) {
      throw new ConflictException("Código de expedição já utilizado por outra expedição");
    }

    if (dto.quantidadeMaximaParticipantes() < expedicao.getParticipacoes().size()) {
      throw new ConflictException(
          "Quantidade máxima de participantes não pode ser menor que o total já inscrito ("
              + expedicao.getParticipacoes().size() + ")"
      );
    }

    Caverna novaCaverna = encontrarCaverna(dto.idCaverna());
    boolean trocouCaverna = !Objects.equals(expedicao.getCaverna().getIdCaverna(), novaCaverna.getIdCaverna());

    if (trocouCaverna && !expedicao.getColetas().isEmpty()) {
      throw new ConflictException("Não é permitido alterar a caverna de uma expedição que já possui coletas científicas");
    }

    List<SetorPesquisa> novosSetores = validarECarregarSetores(dto.idsSetores(), novaCaverna);

    mapper.atualizarEntidade(dto, expedicao);

    if (trocouCaverna) {
      expedicao.getCaverna().getExpedicoes().remove(expedicao);
      novaCaverna.addExpedicao(expedicao);
    }

    sincronizarSetores(expedicao, novosSetores);

    PlanoSeguranca plano = expedicao.getPlanoSeguranca();
    if (plano == null) {
      plano = new PlanoSeguranca();
      expedicao.addPlanoSeguranca(plano);
    }
    mapper.atualizarPlano(dto.planoSeguranca(), plano);

    return mapper.toDTO(repository.saveAndFlush(expedicao));
  }

  @Transactional
  public void excluir(Long id) {
    Expedicao expedicao = encontrar(id);

    if (movimentacaoRepository.existsByExpedicaoIdExpedicao(id)) {
      throw new ConflictException("Não é possível excluir a expedição pois existem movimentações de equipamentos vinculadas");
    }

    for (ParticipacaoExpedicao participacao : expedicao.getParticipacoes()) {
      if (participacao.getPessoa() != null) {
        participacao.getPessoa().getParticipacoes().remove(participacao);
      }
    }

    for (ColetaCientifica coleta : expedicao.getColetas()) {
      if (coleta.getPesquisadorResponsavel() != null) {
        coleta.getPesquisadorResponsavel().getColetaCientificas().remove(coleta);
      }
      if (coleta.getSetor() != null) {
        coleta.getSetor().getColetas().remove(coleta);
      }
    }

    for (SetorPesquisa setor : new ArrayList<>(expedicao.getSetores())) {
      setor.getExpedicoes().remove(expedicao);
    }
    expedicao.getSetores().clear();
    expedicao.getCaverna().getExpedicoes().remove(expedicao);

    repository.delete(expedicao);
    repository.flush();
  }

  private void validarDatas(ExpedicaoRequest dto) {
    if (!dto.terminoPrevisto().isAfter(dto.inicioPrevisto())) {
      throw new InvalidDataException("O término previsto deve ser posterior ao início previsto");
    }
  }

  private List<SetorPesquisa> validarECarregarSetores(List<Long> idsSetores, Caverna caverna) {
    if (idsSetores == null || idsSetores.isEmpty()) {
      return List.of();
    }
    Set<Long> idsUnicos = new LinkedHashSet<>(idsSetores);
    List<SetorPesquisa> resultado = new ArrayList<>();
    for (Long idSetor : idsUnicos) {
      SetorPesquisa setor = setorRepository.findById(idSetor)
          .orElseThrow(() -> new ResourceNotFoundException("Setor de pesquisa não encontrado: " + idSetor));
      if (!Objects.equals(setor.getCaverna().getIdCaverna(), caverna.getIdCaverna())) {
        throw new InvalidDataException(
            "O setor " + idSetor + " (" + setor.getDenominacao() + ") não pertence à caverna informada"
        );
      }
      resultado.add(setor);
    }
    return resultado;
  }

  private void sincronizarSetores(Expedicao expedicao, List<SetorPesquisa> novosSetores) {
    for (SetorPesquisa atual : new ArrayList<>(expedicao.getSetores())) {
      if (!novosSetores.contains(atual)) {
        atual.getExpedicoes().remove(expedicao);
        expedicao.getSetores().remove(atual);
      }
    }
    for (SetorPesquisa novo : novosSetores) {
      expedicao.addSetor(novo);
    }
  }

  private Expedicao encontrar(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Expedição não encontrada: " + id));
  }

  private Caverna encontrarCaverna(Long id) {
    return cavernaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Caverna não encontrada: " + id));
  }
}
