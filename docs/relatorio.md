# Relatorio de consultas da aplicação

O relatório foi feito dentro da classe `Application`, usando o próprio menu da aplicação A opção criada para isso e:

```text
19 - Gerar relatorio com uma amostra de cada busca
```

Ao escolher essa opção, o método `gerarRelatorioBuscas` e executado. Ele nao percorre todos os dados retornados pelas consultas; para cada busca, ele chama o método correspondente no repository e mostra apenas o primeiro resultado encontrado.

Antes de chamar algumas consultas, o método busca um registro base de cada entidade necessaria, como `Caverna`, `Expedicao`, `ColetaCientifica`, `Equipamento`, `Pesquisador`, `PlanoSeguranca`, `RelatorioFinal` e `SetorPesquisa`. Esses registros base servem apenas para montar os parâmetros exigidos pelas buscas.

## Consultas chamadas no relatório

O comando da aplicação chama as seguintes buscas:

- `CavernaRepository.findById`
- `CavernaRepository.buscarPorMunicipioEAcesso`
- `ExpedicaoRepository.buscarPorSituacao`
- `ExpedicaoRepository.listarResumoPorPeriodoESituacao`
- `ExpedicaoRepository.buscarDetalhesComParticipantes`
- `ColetaRepository.buscarPorExpedicao`
- `AutorizacaoAmbientalRepository.baixarArquivoPdfPorExpedicao`
- `PlanoSegurancaRepository.baixarMapaRotaPorExpedicao`
- `RelatorioFinalRepository.baixarArquivoCompletoPorExpedicao`
- `AmostraRepository.buscarAmostrasPorColeta`
- `EquipamentoRepository.equipamentosDisponiveisPorData`
- `MovimentacaoEquipamentoRepository.buscarHistoricoPorEquipamento`
- `PesquisadorRepository.buscarPorArea`
- `PesquisadorRepository.buscarComColetas`
- `PesquisadorRepository.buscarPorBolsaAcimaDaMedia`
- `PlanoSegurancaRepository.buscarPorNecessidadeEquipeMedica`
- `RelatorioFinalRepository.buscarPorSituacao`
- `SetorPesquisaRepository.buscarPorCavernaESituacao`

## Saida exibida

A saída:

```text
=== Relatorio de consultas dos repositories ===
- CavernaRepository.findById: Caverna 1 | nome: Gruta do Cristal | municipio: Joao Pessoa | uf: PB | acesso: sim
- CavernaRepository.buscarPorMunicipioEAcesso: Caverna 1 | nome: Gruta do Cristal | municipio: Joao Pessoa | uf: PB | acesso: sim
- ExpedicaoRepository.buscarPorSituacao: Expedicao 1 | codigo: EXP-001 | titulo: Grupo Ametista | caverna: Gruta do Cristal | inicio: 07/09/2026 22:24 | termino: 09/09/2026 22:24 | situacao: CONCLUIDA
- ExpedicaoRepository.listarResumoPorPeriodoESituacao: Expedicao 1 | codigo: EXP-001 | titulo: Grupo Ametista | caverna: Gruta do Cristal | inicio: 07/09/2026 22:24 | termino: 09/09/2026 22:24 | situacao: CONCLUIDA
- ExpedicaoRepository.buscarDetalhesComParticipantes: Expedicao 1 | codigo: EXP-001 | titulo: Grupo Ametista | caverna: Gruta do Cristal | inicio: 07/09/2026 22:24 | termino: 09/09/2026 22:24 | situacao: CONCLUIDA
- ColetaRepository.buscarPorExpedicao: Coleta 1 | data: 08/09/2026 02:24 | setor: Salao Principal | responsavel: Luca | situacao: VALIDADA
- AutorizacaoAmbientalRepository.baixarArquivoPdfPorExpedicao: sem arquivo.
- PlanoSegurancaRepository.baixarMapaRotaPorExpedicao: sem arquivo.
- RelatorioFinalRepository.baixarArquivoCompletoPorExpedicao: sem arquivo.
- AmostraRepository.buscarAmostrasPorColeta: Amostra 2 | codigo: AMT-AGUA-02 | categoria: AGUA | conservacao: COMPROMETIDA | quantidade: 1.250 L | perigoso: nao
- EquipamentoRepository.equipamentosDisponiveisPorData: Equipamento 2 | codigo: EQ-RAD-002 | nome: Radio comunicador | tipo: COMUNICACAO | situacao: DISPONIVEL
- MovimentacaoEquipamentoRepository.buscarHistoricoPorEquipamento: Movimentacao 1 | equipamento: GPS de mapeamento | expedicao: EXP-001 | responsavel: Luca | retirada: 07/09/2026 20:24 | devolucao prevista: 10/09/2026 02:24 | devolucao efetiva: 10/09/2026 00:24
- PesquisadorRepository.buscarPorArea: Pesquisador 1 | nome: Luca | area: Bioespeleologia | titulacao: Mestrando | bolsa: 180.00
- PesquisadorRepository.buscarComColetas: Pesquisador 1 | nome: Luca | area: Bioespeleologia | titulacao: Mestrando | bolsa: 180.00
- PesquisadorRepository.buscarPorBolsaAcimaDaMedia: Pesquisador 1 | nome: Luca | area: Bioespeleologia | titulacao: Mestrando | bolsa: 180.00
- PlanoSegurancaRepository.buscarPorNecessidadeEquipeMedica: Plano 1 | expedicao: EXP-001 | ponto encontro: Base externa - EXP-001 | equipe medica: nao
- RelatorioFinalRepository.buscarPorSituacao: Relatorio 1 | titulo: Relatorio Ametista | expedicao: EXP-001 | situacao: APROVADO | paginas: 12
- SetorPesquisaRepository.buscarPorCavernaESituacao: Setor 1 | denominacao: Salao Principal | caverna: Gruta do Cristal | dificuldade: BAIXO | situacao: SECO
```

## Relacao com as opcoes individuais

As opções de `1` a `18` permitem executar cada busca separadamente pelo menu. A opção `19` centraliza essas mesmas buscas em um único relatório, usando uma amostra de cada consulta.

---

## Segurança da API (Autenticação, Autorização e Revogação de Tokens)

A segurança da aplicação web foi construída com **Spring Security** e **OAuth2 Resource Server (JWT)** em modo **stateless** (`SessionCreationPolicy.STATELESS`), garantindo que nenhuma sessão HTTP seja mantida em memória no servidor.

### 1. Armazenamento de Senhas e Emissão de JWT (`AutenticacaoService`)
- Os usuários são persistidos na tabela `tb_usuario` (`Usuario`), contendo `login` único, `senha` criptografada com **BCrypt** (`BCryptPasswordEncoder`), `perfil` (`ADMINISTRADOR`, `PESQUISADOR` ou `CONSULTA`), flag `ativo` e contador `tokenVersion`.
- No endpoint público `POST /api/autenticacao/login`, o `AutenticacaoService` verifica se o usuário existe, está ativo (`Usuario::isAtivo`) e se a senha informada confere com o hash BCrypt (`PasswordEncoder.matches`).
- Quando válido, é emitido um token **JWT assinado com HMAC-SHA256 (`HS256`)** usando chave secreta de no mínimo 32 bytes (`app.jwt.secret`), com validade de 3600 segundos (1 hora) e os seguintes *claims*:
  - `iss`: `"caveresearch"`
  - `sub`: login do usuário
  - `perfil`: nome do perfil (`ADMINISTRADOR`, `PESQUISADOR` ou `CONSULTA`)
  - `tokenVersion`: versão atual do token do usuário no banco

### 2. Validação do Token e Revogação Imediata via `tokenVersion` (`UsuarioTokenValidator`)
- Cada requisição autenticada passa pelo `NimbusJwtDecoder`, que combina o validador padrão de assinatura/expiração/issuer com o validador customizado `UsuarioTokenValidator`.
- O `UsuarioTokenValidator` consulta o usuário pelo `sub` (login) e exige que:
  1. O usuário exista e continue `ativo == true`;
  2. O perfil gravado no banco seja igual ao claim `perfil` do JWT;
  3. O `tokenVersion` do banco seja igual ao claim `tokenVersion` do JWT.
- Sempre que um administrador altera o perfil (`PATCH /api/usuarios/{id}/perfil`) ou desativa/ativa a conta (`PATCH /api/usuarios/{id}/status`), os métodos `setPerfil` e `setAtivo` da entidade `Usuario` incrementam `this.tokenVersion++`. Com isso, todos os JWTs emitidos anteriormente para aquele usuário são **invalidados imediatamente**, mesmo antes de expirarem.
- Além disso, o `UsuarioService` utiliza bloqueio pessimista (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) ao consultar os administradores ativos para impedir que alterações concorrentes desativem ou rebaixem o **último administrador ativo** do sistema.

### 3. Controle de Acesso em Duas Camadas (`SecurityFilterChain` e `@PreAuthorize`)
- O `JwtAuthenticationConverter` converte o claim `perfil` do JWT na autoridade `ROLE_<PERFIL>` do Spring Security.
- A autorização é aplicada em duas camadas:
  1. **Filtro HTTP (`SecurityConfig`)**:
     - `POST /api/autenticacao/login`, `/swagger-ui/**` e `/v3/api-docs/**`: públicos (`permitAll()`);
     - `/api/usuarios/**`: restrito a `hasRole("ADMINISTRADOR")`;
     - `GET /api/**`: permitido para `CONSULTA`, `PESQUISADOR` e `ADMINISTRADOR`;
     - `POST`, `PUT`, `PATCH`, `DELETE /api/**`: permitido apenas para `PESQUISADOR` e `ADMINISTRADOR`.
  2. **Segurança em Nível de Método (`@EnableMethodSecurity` e `@PreAuthorize`)**:
     - Todos os endpoints dos controllers declaram explicitamente `@PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")` nas operações de leitura/download e `@PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")` nas operações de criação, atualização, exclusão e upload (e `@PreAuthorize("hasRole('ADMINISTRADOR')")` em `UsuarioController`).

### 4. Respostas Padronizadas 401 e 403 (`SecurityResponseHandler` e `GlobalExceptionHandler`)
- Falhas de autenticação (token ausente, expirado, assinatura inválida ou `tokenVersion` revogado) e falhas de autorização (perfil sem permissão, como `CONSULTA` tentando `POST`/`PUT`/`DELETE`) são interceptadas tanto na cadeia de filtros (`SecurityResponseHandler` como `AuthenticationEntryPoint` e `AccessDeniedHandler`) quanto nos métodos (`GlobalExceptionHandler`), retornando sempre o JSON padronizado `ErrorResponse` com `timestamp`, `status` (`401` ou `403`), `message`, `path` e `errors`.

---

## Consulta Dinâmica de Expedições com Criteria API e SQL Gerado

Para atender à busca flexível de expedições na API REST (`GET /api/expedicoes/filtro`), foi implementado o fragmento customizado `ExpedicaoJpaRepositoryCustom` / `ExpedicaoJpaRepositoryImpl` utilizando a **Jakarta Persistence Criteria API** combinada com paginação (`Pageable` / `Page<ExpedicaoResponse>`).

### 1. Os Quatro Filtros Dinâmicos (`ExpedicaoFiltroRequest`)
A consulta aceita quatro filtros opcionais que só são adicionados à cláusula `WHERE` quando informados pelo cliente:
1. **`titulo` (`String`)**: busca textual parcial e *case-insensitive* no título da expedição:
   ```java
   cb.like(cb.lower(expedicao.get("titulo")), "%" + filtro.titulo().trim().toLowerCase() + "%")
   ```
2. **`situacao` (`SituacaoExpedicao`)**: filtro de igualdade pelo enum da situação (`PLANEJADA`, `AUTORIZADA`, `EM_ANDAMENTO`, `CONCLUIDA`, `CANCELADA`):
   ```java
   cb.equal(expedicao.get("situacao"), filtro.situacao())
   ```
3. **`idCaverna` (`Long`)**: filtro de igualdade navegando pelo relacionamento `@ManyToOne` com `Caverna`:
   ```java
   cb.equal(expedicao.get("caverna").get("idCaverna"), filtro.idCaverna())
   ```
4. **`inicioAPartirDe` (`LocalDateTime`)**: filtro de limite inferior (`>=`) sobre a data/hora de início previsto:
   ```java
   cb.greaterThanOrEqualTo(expedicao.get("inicioPrevisto"), filtro.inicioAPartirDe())
   ```

### 2. Prevenção de N+1 e Proteção contra Carregamento de `@Lob`
Na consulta principal de dados, são aplicados dois `fetch` em relacionamentos `ToOne`:
```java
expedicao.fetch("caverna", JoinType.INNER);
expedicao.fetch("planoSeguranca", JoinType.LEFT);
```
- Isso busca `Caverna` e `PlanoSeguranca` junto com as expedições. O DTO também acessa os setores, carregados em lotes de ate 32 expedicoes por `@BatchSize`. Na verificacao com PostgreSQL, uma consulta adicional carregou os setores de quatro expedicoes usando `id_expedicao = any (?)`.
- `PlanoSeguranca.mapaRota` está mapeado com `@Lob @Basic(fetch = FetchType.LAZY)`. Esse mapeamento, por si só, não garante que o binário fique fora da consulta em todas as configurações do Hibernate; confira o SQL e o carregamento efetivo antes de afirmar isso na apresentação.
- A paginação é realizada diretamente no banco de dados via `setFirstResult((int) pageable.getOffset())` e `setMaxResults(pageable.getPageSize())`, pois nenhum `JOIN FETCH` em coleção (`OneToMany`/`ManyToMany`) é feito na query paginada.

### 3. Exemplo de SQL para o PostgreSQL

O exemplo abaixo ilustra a consulta principal e a contagem com os quatro filtros. A seleção de colunas, os aliases e as consultas adicionais dependem da versão e da configuração do Hibernate e devem ser conferidos no console durante a demonstração. Os valores dos filtros são parâmetros (`?`).

#### a) Consulta Principal Paginada (Dados + `JOIN FETCH` + `ORDER BY` + `OFFSET/LIMIT`)
```sql
SELECT
    e1_0.id_expedicao,
    e1_0.cancelamento_emergencial,
    e1_0.id_caverna,
    c1_0.id_caverna,
    c1_0.acesso_permitido,
    c1_0.altitude,
    c1_0.cod_cadastro_ambiental,
    c1_0.data_ultima_inspecao,
    c1_0.extensao_conhecida,
    c1_0.datum_geodesico,
    c1_0.latitude,
    c1_0.longitude,
    c1_0.municipio,
    c1_0.nome,
    c1_0.uf,
    e1_0.codigo_expedicao,
    e1_0.custo_realizado,
    e1_0.inicio_previsto,
    e1_0.objetivo,
    e1_0.orcamento_aprovado,
    e1_0.quantidade_maxima_participantes,
    e1_0.situacao,
    e1_0.termino_previsto,
    e1_0.titulo,
    ps1_0.id_plano_seguranca,
    ps1_0.id_expedicao,
    ps1_0.necessita_equipe_medica,
    ps1_0.ponto_externo_encontro,
    ps1_0.procedimentos_evacuacao,
    ps1_0.telefone_emergencia,
    ps1_0.tempo_maximo_sem_comunicacao_horas
FROM
    tb_expedicao e1_0
JOIN
    tb_caverna c1_0 ON c1_0.id_caverna = e1_0.id_caverna
LEFT JOIN
    tb_plano_seguranca ps1_0 ON e1_0.id_expedicao = ps1_0.id_expedicao
WHERE
    LOWER(e1_0.titulo) LIKE ?
    AND e1_0.situacao = ?
    AND e1_0.id_caverna = ?
    AND e1_0.inicio_previsto >= ?
ORDER BY
    e1_0.inicio_previsto ASC
OFFSET ? ROWS
FETCH FIRST ? ROWS ONLY;
```

#### b) Consulta de Contagem Total (`COUNT`) para Metadados da Página (`totalElements` e `totalPages`)
A query de contagem reutiliza o mesmo método `criarPredicados(...)`, mas sem os `JOIN FETCH` e sem `ORDER BY`, gerando um `SELECT COUNT(*)` leve no PostgreSQL:
```sql
SELECT
    COUNT(e1_0.id_expedicao)
FROM
    tb_expedicao e1_0
WHERE
    LOWER(e1_0.titulo) LIKE ?
    AND e1_0.situacao = ?
    AND e1_0.id_caverna = ?
    AND e1_0.inicio_previsto >= ?;
```
Caso algum dos 4 filtros seja omitido na requisição HTTP (por exemplo, enviando apenas `idCaverna=1`), o método `criarPredicados` não adiciona os predicados correspondentes e o SQL gerado contém na cláusula `WHERE` apenas `e1_0.id_caverna = ?`.

A ordenacao usa os campos permitidos enviados em `sort`; sem esse parametro, usa `inicioPrevisto` e `idExpedicao` em ordem crescente. O SQL acima mostra um exemplo de ordenacao, que varia conforme a requisicao.

