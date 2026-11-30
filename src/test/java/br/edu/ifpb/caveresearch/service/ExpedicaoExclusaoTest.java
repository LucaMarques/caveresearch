package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.amostra.AmostraRequest;
import br.edu.ifpb.caveresearch.dto.autorizacao.AutorizacaoAmbientalRequest;
import br.edu.ifpb.caveresearch.dto.coleta.ColetaCientificaRequest;
import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoFiltroRequest;
import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoRequest;
import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoResponse;
import br.edu.ifpb.caveresearch.dto.expedicao.PlanoSegurancaExpedicaoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import br.edu.ifpb.caveresearch.dto.movimentacaoEquipamento.MovimentacaoEquipamentoRequest;
import br.edu.ifpb.caveresearch.dto.participacao.ParticipacaoExpedicaoRequest;
import br.edu.ifpb.caveresearch.dto.relatorio.RelatorioFinalRequest;
import br.edu.ifpb.caveresearch.exception.ConflictException;
import br.edu.ifpb.caveresearch.model.embeddable.Endereco;
import br.edu.ifpb.caveresearch.model.embeddable.Localizacao;
import br.edu.ifpb.caveresearch.model.entity.Caverna;
import br.edu.ifpb.caveresearch.model.entity.Equipamento;
import br.edu.ifpb.caveresearch.model.entity.Pesquisador;
import br.edu.ifpb.caveresearch.model.entity.SetorPesquisa;
import br.edu.ifpb.caveresearch.model.enums.CategoriaAmostra;
import br.edu.ifpb.caveresearch.model.enums.CondicaoConservacao;
import br.edu.ifpb.caveresearch.model.enums.NivelDificuldadeSetor;
import br.edu.ifpb.caveresearch.model.enums.PapelParticipante;
import br.edu.ifpb.caveresearch.model.enums.SituacaoAutorizacao;
import br.edu.ifpb.caveresearch.model.enums.SituacaoEquipamento;
import br.edu.ifpb.caveresearch.model.enums.SituacaoExpedicao;
import br.edu.ifpb.caveresearch.model.enums.SituacaoRelatorio;
import br.edu.ifpb.caveresearch.model.enums.SituacaoSetor;
import br.edu.ifpb.caveresearch.model.enums.SituacaoValidacaoColeta;
import br.edu.ifpb.caveresearch.model.enums.TipoEquipamento;
import br.edu.ifpb.caveresearch.repository.spring.AmostraJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.AutorizacaoAmbientalJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.CavernaJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ColetaCientificaJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.EquipamentoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ExpedicaoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.MovimentacaoEquipamentoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ParticipacaoExpedicaoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.PesquisadorJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.PlanoSegurancaJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.RelatorioFinalJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.SetorPesquisaJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
    "app.seed.enabled=false",
    "app.jwt.secret=chave-secreta-para-testes-automatizados-32bytes"
})
@Transactional
class ExpedicaoExclusaoTest {

  @Autowired
  private ExpedicaoService expedicaoService;

  @Autowired
  private AutorizacaoAmbientalService autorizacaoService;

  @Autowired
  private RelatorioFinalService relatorioService;

  @Autowired
  private ParticipacaoExpedicaoService participacaoService;

  @Autowired
  private ColetaCientificaService coletaService;

  @Autowired
  private AmostraService amostraService;

  @Autowired
  private MovimentacaoEquipamentoService movimentacaoService;

  @Autowired
  private ExpedicaoJpaRepository expedicaoRepository;

  @Autowired
  private PlanoSegurancaJpaRepository planoRepository;

  @Autowired
  private AutorizacaoAmbientalJpaRepository autorizacaoRepository;

  @Autowired
  private RelatorioFinalJpaRepository relatorioRepository;

  @Autowired
  private ParticipacaoExpedicaoJpaRepository participacaoRepository;

  @Autowired
  private ColetaCientificaJpaRepository coletaRepository;

  @Autowired
  private AmostraJpaRepository amostraRepository;

  @Autowired
  private MovimentacaoEquipamentoJpaRepository movimentacaoRepository;

  @Autowired
  private CavernaJpaRepository cavernaRepository;

  @Autowired
  private SetorPesquisaJpaRepository setorRepository;

  @Autowired
  private PesquisadorJpaRepository pesquisadorRepository;

  @Autowired
  private EquipamentoJpaRepository equipamentoRepository;

  @Test
  void deveExcluirExpedicaoEmCascataComPlanoAutorizacaoRelatorioParticipacoesEColetasSemMovimentacoes() {
    String sufixo = UUID.randomUUID().toString().substring(0, 8);

    Caverna caverna = criarCaverna(sufixo);
    SetorPesquisa setor = criarSetor(caverna, sufixo);
    Pesquisador pesquisador = criarPesquisador("991" + sufixo.replaceAll("[^0-9]", "0").substring(0, 8), 880001);

    ExpedicaoResponse expedicao = expedicaoService.cadastrar(new ExpedicaoRequest(
        "EXP-CASC-" + sufixo,
        "Expedicao Teste Cascade",
        "Testar exclusao em cascata de todos os dependentes",
        LocalDateTime.of(2027, 5, 10, 8, 0),
        LocalDateTime.of(2027, 5, 12, 18, 0),
        new BigDecimal("4000.00"),
        BigDecimal.ZERO,
        5,
        SituacaoExpedicao.PLANEJADA,
        false,
        caverna.getIdCaverna(),
        List.of(setor.getIdSetor()),
        new PlanoSegurancaExpedicaoRequest(
            "Evacuacao padrao",
            "Ponto externo A",
            2,
            "193",
            false
        )
    ));

    Long idExpedicao = expedicao.idExpedicao();
    Long idPlano = expedicao.idPlanoSeguranca();
    assertNotNull(idPlano);

    AutorizacaoAmbientalRequest autReq = new AutorizacaoAmbientalRequest();
    autReq.setNumero("AUT-CASC-" + sufixo);
    autReq.setOrgaoEmissor("IBAMA");
    autReq.setDataEmissao(LocalDate.of(2027, 1, 10));
    autReq.setDataValidade(LocalDate.of(2027, 12, 31));
    autReq.setSituacao(SituacaoAutorizacao.DEFERIDO);
    autReq.setObservacoes("Autorizacao teste cascade");
    autReq.setIdExpedicao(idExpedicao);
    Long idAutorizacao = autorizacaoService.cadastrar(autReq).idAutorizacaoAmbiental();

    RelatorioFinalRequest relReq = new RelatorioFinalRequest();
    relReq.setTitulo("Relatorio Teste Cascade");
    relReq.setResumo("Resumo do relatorio para teste de cascade");
    relReq.setDataSubmissao(LocalDate.of(2027, 5, 15));
    relReq.setNumeroTotalPaginas(10);
    relReq.setSituacao(SituacaoRelatorio.RASCUNHO);
    relReq.setPublicacaoAutorizada(false);
    relReq.setIdExpedicao(idExpedicao);
    Long idRelatorio = relatorioService.cadastrar(relReq).idRelatorioFinal();

    Long idParticipacao = participacaoService.cadastrar(new ParticipacaoExpedicaoRequest(
        idExpedicao,
        pesquisador.getIdPessoa(),
        PapelParticipante.COORDENADOR,
        LocalDate.of(2027, 5, 1),
        new BigDecimal("150.00"),
        3,
        true,
        "Coordenador teste cascade"
    )).idParticipacaoExpedicao();

    Long idColeta = coletaService.cadastrar(new ColetaCientificaRequest(
        LocalDateTime.of(2027, 5, 10, 14, 0),
        "Coleta manual",
        "Ponto 1",
        new BigDecimal("22.50"),
        new BigDecimal("80.00"),
        new BigDecimal("15.00"),
        "Observacao coleta",
        SituacaoValidacaoColeta.VALIDADA,
        pesquisador.getIdPessoa(),
        setor.getIdSetor(),
        idExpedicao
    )).idColeta();

    Long idAmostra = amostraService.cadastrar(new AmostraRequest(
        "AMO-CASC-" + sufixo,
        new BigDecimal("0.500"),
        "kg",
        LocalDate.of(2027, 5, 10),
        CategoriaAmostra.ROCHA,
        CondicaoConservacao.ADEQUADA,
        false,
        "Amostra cascade",
        idColeta
    )).idAmostra();

    // Executa a exclusao da expedicao
    expedicaoService.excluir(idExpedicao);

    // Verifica que a expedicao e todos os dependentes com cascade=ALL e orphanRemoval foram removidos
    assertFalse(expedicaoRepository.existsById(idExpedicao));
    assertFalse(planoRepository.existsById(idPlano));
    assertFalse(autorizacaoRepository.existsById(idAutorizacao));
    assertFalse(relatorioRepository.existsById(idRelatorio));
    assertFalse(participacaoRepository.existsById(idParticipacao));
    assertFalse(coletaRepository.existsById(idColeta));
    assertFalse(amostraRepository.existsById(idAmostra));

    // Verifica que as entidades independentes (Caverna, SetorPesquisa, Pesquisador) continuam existindo
    assertTrue(cavernaRepository.existsById(caverna.getIdCaverna()));
    assertTrue(setorRepository.existsById(setor.getIdSetor()));
    assertTrue(pesquisadorRepository.existsById(pesquisador.getIdPessoa()));
  }

  @Test
  void deveBloquearExclusaoDeExpedicaoComMovimentacaoDeEquipamentoEPermitirAposRemoverMovimentacao() {
    String sufixo = UUID.randomUUID().toString().substring(0, 8);

    Caverna caverna = criarCaverna(sufixo);
    SetorPesquisa setor = criarSetor(caverna, sufixo);
    Pesquisador pesquisador = criarPesquisador("992" + sufixo.replaceAll("[^0-9]", "0").substring(0, 8), 880002);
    Equipamento equipamento = criarEquipamento(sufixo);

    ExpedicaoResponse expedicao = expedicaoService.cadastrar(new ExpedicaoRequest(
        "EXP-MOV-" + sufixo,
        "Expedicao Com Movimentacao",
        "Testar bloqueio de exclusao por movimentacao sem cascade",
        LocalDateTime.of(2027, 6, 1, 8, 0),
        LocalDateTime.of(2027, 6, 3, 18, 0),
        new BigDecimal("3000.00"),
        BigDecimal.ZERO,
        4,
        SituacaoExpedicao.EM_ANDAMENTO,
        false,
        caverna.getIdCaverna(),
        List.of(setor.getIdSetor()),
        new PlanoSegurancaExpedicaoRequest(
            "Evacuacao vertical",
            "Base externa B",
            2,
            "193",
            true
        )
    ));

    Long idExpedicao = expedicao.idExpedicao();
    Long idPlano = expedicao.idPlanoSeguranca();

    Long idMovimentacao = movimentacaoService.cadastrar(new MovimentacaoEquipamentoRequest(
        LocalDateTime.of(2027, 6, 1, 7, 0),
        LocalDateTime.of(2027, 6, 3, 20, 0),
        null,
        "Perfeito estado",
        null,
        null,
        equipamento.getIdEquipamento(),
        idExpedicao,
        pesquisador.getIdPessoa()
    )).idMovimentacao();

    // Tentar excluir com movimentacao vinculada deve lancar ConflictException (409)
    ConflictException erro = assertThrows(ConflictException.class, () -> expedicaoService.excluir(idExpedicao));
    assertTrue(erro.getMessage().toLowerCase().contains("movimenta"));

    // Expedicao, plano e movimentacao continuam no banco
    assertTrue(expedicaoRepository.existsById(idExpedicao));
    assertTrue(planoRepository.existsById(idPlano));
    assertTrue(movimentacaoRepository.existsById(idMovimentacao));

    // Apos remover a movimentacao, a exclusao da expedicao deve funcionar normalmente
    movimentacaoService.delete(idMovimentacao);
    assertFalse(movimentacaoRepository.existsById(idMovimentacao));

    expedicaoService.excluir(idExpedicao);
    assertFalse(expedicaoRepository.existsById(idExpedicao));
    assertFalse(planoRepository.existsById(idPlano));
  }

  @Test
  void deveRejeitarSetorQueNaoPertenceACavernaDaExpedicao() {
    String sufixo = UUID.randomUUID().toString().substring(0, 8);

    Caverna caverna1 = criarCaverna("C1-" + sufixo);
    Caverna caverna2 = criarCaverna("C2-" + sufixo);
    SetorPesquisa setorCaverna2 = criarSetor(caverna2, sufixo);

    var requestInvalido = new ExpedicaoRequest(
        "EXP-SETOR-INV-" + sufixo,
        "Expedicao Setor Invalido",
        "Setor de outra caverna",
        LocalDateTime.of(2027, 7, 1, 8, 0),
        LocalDateTime.of(2027, 7, 2, 18, 0),
        new BigDecimal("2000.00"),
        BigDecimal.ZERO,
        4,
        SituacaoExpedicao.PLANEJADA,
        false,
        caverna1.getIdCaverna(),
        List.of(setorCaverna2.getIdSetor()),
        new PlanoSegurancaExpedicaoRequest("Rota A", "Ponto A", 2, "193", false)
    );

    var ex = assertThrows(
        br.edu.ifpb.caveresearch.exception.InvalidDataException.class,
        () -> expedicaoService.cadastrar(requestInvalido)
    );
    assertEquals(
        "O setor " + setorCaverna2.getIdSetor() + " (" + setorCaverna2.getDenominacao() + ") não pertence à caverna informada",
        ex.getMessage()
    );
  }

  @Test
  void deveConsultarExpedicoesDinamicamenteComCriteriaApiQuatroFiltrosEPaginacao() {
    String sufixo = UUID.randomUUID().toString().substring(0, 8);

    Caverna caverna1 = criarCaverna("CRIT1-" + sufixo);
    Caverna caverna2 = criarCaverna("CRIT2-" + sufixo);
    SetorPesquisa setor1 = criarSetor(caverna1, "S1-" + sufixo);
    SetorPesquisa setor2 = criarSetor(caverna2, "S2-" + sufixo);

    PlanoSegurancaExpedicaoRequest planoPadrao = new PlanoSegurancaExpedicaoRequest(
        "Evacuacao padrao", "Base", 2, "193", false
    );

    expedicaoService.cadastrar(new ExpedicaoRequest(
        "EXP-CRIT-1-" + sufixo,
        "Expedicao Cristal Alfa " + sufixo,
        "Objetivo 1",
        LocalDateTime.of(2028, 3, 10, 8, 0),
        LocalDateTime.of(2028, 3, 12, 18, 0),
        new BigDecimal("3000.00"),
        BigDecimal.ZERO,
        5,
        SituacaoExpedicao.PLANEJADA,
        false,
        caverna1.getIdCaverna(),
        List.of(setor1.getIdSetor()),
        planoPadrao
    ));

    ExpedicaoResponse expAlvo = expedicaoService.cadastrar(new ExpedicaoRequest(
        "EXP-CRIT-2-" + sufixo,
        "Expedicao Cristal Beta " + sufixo,
        "Objetivo 2",
        LocalDateTime.of(2028, 6, 15, 8, 0),
        LocalDateTime.of(2028, 6, 18, 18, 0),
        new BigDecimal("4500.00"),
        new BigDecimal("1000.00"),
        6,
        SituacaoExpedicao.EM_ANDAMENTO,
        false,
        caverna1.getIdCaverna(),
        List.of(setor1.getIdSetor()),
        planoPadrao
    ));

    expedicaoService.cadastrar(new ExpedicaoRequest(
        "EXP-CRIT-3-" + sufixo,
        "Expedicao Calcita Gama " + sufixo,
        "Objetivo 3",
        LocalDateTime.of(2028, 8, 1, 8, 0),
        LocalDateTime.of(2028, 8, 4, 18, 0),
        new BigDecimal("5000.00"),
        BigDecimal.ZERO,
        6,
        SituacaoExpedicao.EM_ANDAMENTO,
        false,
        caverna2.getIdCaverna(),
        List.of(setor2.getIdSetor()),
        planoPadrao
    ));

    // Combina os 4 filtros simultaneamente: titulo parcial, situacao, idCaverna e inicioAPartirDe
    ExpedicaoFiltroRequest filtroCompleto = new ExpedicaoFiltroRequest(
        "cristal",
        SituacaoExpedicao.EM_ANDAMENTO,
        caverna1.getIdCaverna(),
        LocalDateTime.of(2028, 5, 1, 0, 0)
    );

    Page<ExpedicaoResponse> pagina = expedicaoService.buscarComFiltros(filtroCompleto, PageRequest.of(0, 5));
    assertEquals(1, pagina.getTotalElements());
    assertEquals(expAlvo.idExpedicao(), pagina.getContent().getFirst().idExpedicao());

    // Testa filtro apenas por caverna com paginacao (tamanho 1 por pagina -> total 2 elementos, 2 paginas)
    ExpedicaoFiltroRequest filtroPorCaverna = new ExpedicaoFiltroRequest(
        null, null, caverna1.getIdCaverna(), null
    );
    Page<ExpedicaoResponse> paginaCaverna = expedicaoService.buscarComFiltros(filtroPorCaverna, PageRequest.of(0, 1));
    assertEquals(2, paginaCaverna.getTotalElements());
    assertEquals(2, paginaCaverna.getTotalPages());
    assertEquals(1, paginaCaverna.getContent().size());
  }

  private Caverna criarCaverna(String sufixo) {
    return cavernaRepository.saveAndFlush(Caverna.builder()
        .nomeOficial("Caverna Teste " + sufixo)
        .codigoAmbiental("PB-TST-" + sufixo)
        .municipio("Joao Pessoa")
        .unidadeFederativa("PB")
        .localizacao(Localizacao.builder()
            .latitude(new BigDecimal("-7.1200000"))
            .longitude(new BigDecimal("-34.8800000"))
            .datumGeodesico("SIRGAS 2000")
            .build())
        .altitude(new BigDecimal("100.00"))
        .extensaoConhecida(new BigDecimal("500.0000"))
        .dataUltimaInspecao(LocalDate.now().minusDays(10))
        .acessoPermitido(true)
        .build());
  }

  private SetorPesquisa criarSetor(Caverna caverna, String sufixo) {
    SetorPesquisa setor = SetorPesquisa.builder()
        .denominacao("Setor Teste " + sufixo)
        .dificuldade(NivelDificuldadeSetor.BAIXO)
        .profundidadeMaxima(new BigDecimal("20.00"))
        .extensaoAproximada(new BigDecimal("150.00"))
        .descricao("Setor de teste")
        .riscoInundacao(false)
        .situacaoSetor(SituacaoSetor.SECO)
        .caverna(caverna)
        .build();
    caverna.addSetor(setor);
    return setorRepository.saveAndFlush(setor);
  }

  private Pesquisador criarPesquisador(String cpf, int registro) {
    return pesquisadorRepository.saveAndFlush(Pesquisador.builder()
        .nome("Pesquisador Teste")
        .cpf(cpf)
        .dataNascimento(LocalDate.of(1995, 3, 15))
        .email("teste." + registro + "@caveresearch.local")
        .telefone("83999990000")
        .situacaoAtiva(true)
        .endereco(Endereco.builder()
            .logradouro("Rua Teste")
            .numero("10")
            .complemento("Apto 1")
            .bairro("Centro")
            .cidade("Joao Pessoa")
            .unidadeFederativa("PB")
            .cep("58000000")
            .build())
        .registroInstitucional(registro)
        .areaPrincipalPesquisa("Geologia")
        .titulacao("Doutor")
        .valorDiarioBolsa(new BigDecimal("200.00"))
        .build());
  }

  private Equipamento criarEquipamento(String sufixo) {
    return equipamentoRepository.saveAndFlush(Equipamento.builder()
        .codigoPatrimonial("EQ-TST-" + sufixo)
        .nomeEquipamento("GPS Teste")
        .tipoEquipamento(TipoEquipamento.NAVEGACAO)
        .fabricante("Garmin")
        .valorAquisicao(new BigDecimal("1000.00"))
        .dataCompra(LocalDate.now().minusMonths(6))
        .dataUltimaManutencao(LocalDate.now().minusMonths(1))
        .situacaoEquipamento(SituacaoEquipamento.DISPONIVEL)
        .exigeCalibracao(false)
        .build());
  }
}
