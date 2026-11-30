# Estudo para a apresentacao - tarefa 1

Este documento acompanha a implementacao e a demonstracao da API. O andamento das tarefas esta no [todo.md](../todo.md).

## Caminho de uma requisicao

1. O cliente envia uma requisicao HTTP, por exemplo `POST /api/cavernas`.
2. O Spring Security valida o token Bearer e o perfil exigido; `@PreAuthorize` verifica a permissao do metodo.
3. O `CavernaController` recebe o JSON como `CavernaRequest`, aplica `@Valid` e chama o servico.
4. O `CavernaService` organiza a operacao em uma transacao. O `CavernaMapper` converte o pedido para a entidade e a entidade para o DTO de resposta.
5. `CavernaJpaRepository`, que estende `JpaRepository`, acessa o PostgreSQL. O servico devolve a resposta ao controlador, que define o status e os cabecalhos HTTP.

A entidade nao e devolvida diretamente: `CavernaResponse` seleciona os dados publicos e evita percorrer as listas de expedicoes e setores. O ModelMapper converte o objeto de localizacao da entrada para o objeto incorporavel; os demais campos sao copiados explicitamente.

## Operacoes e permissoes

| Metodo | Caminho | Resultado | Perfil |
| --- | --- | --- | --- |
| POST | `/api/cavernas` | 201 e cabecalho `Location` | PESQUISADOR ou ADMINISTRADOR |
| GET | `/api/cavernas?page=0&size=10&sort=nomeOficial,asc` | 200 e pagina de resultados | CONSULTA, PESQUISADOR ou ADMINISTRADOR |
| GET | `/api/cavernas/{id}` | 200 ou 404 | CONSULTA, PESQUISADOR ou ADMINISTRADOR |
| PUT | `/api/cavernas/{id}` | 200 ou 404; substitui os dados | PESQUISADOR ou ADMINISTRADOR |
| DELETE | `/api/cavernas/{id}` | 204, 404 ou 409 | PESQUISADOR ou ADMINISTRADOR |

Dados invalidos devem produzir 400. Codigo ambiental duplicado e exclusao que viole chave estrangeira podem produzir 409. As restricoes do banco continuam sendo a garantia final contra duplicidade e referencias invalidas. Os conflitos de integridade e os demais erros sao encaminhados ao tratamento global, que padroniza o corpo da resposta. Sem token valido a resposta esperada e 401; sem perfil suficiente, 403.

## Como demonstrar manualmente

1. Configure banco, `JWT_SECRET`, `ADMIN_LOGIN` e `ADMIN_PASSWORD` como descrito no [README](../README.md). Inicie PostgreSQL e a aplicacao.
2. Abra `http://localhost:8080/swagger-ui/index.html`. Em autenticacao, envie login e senha para obter o `accessToken`. No botao **Authorize**, informe o token.
3. Crie uma caverna com o JSON abaixo. Confira o 201 e o cabecalho `Location`, guardando o identificador retornado.
4. Liste com `page`, `size` e `sort`; busque pelo identificador e substitua os dados com PUT. Envie novamente o objeto completo, alterando os campos desejados.
5. Tente cadastro com codigo repetido e com dados invalidos; consulte um ID inexistente. Por fim, remova uma caverna sem dependencias.
6. Repita uma consulta sem token e uma escrita com perfil CONSULTA para demonstrar 401 e 403. Um administrador pode criar o usuario de consulta pelo endpoint de usuarios.

```json
{
  "nomeOficial": "Gruta do Cristal",
  "codigoAmbiental": "PB-CR-0001",
  "municipio": "Joao Pessoa",
  "unidadeFederativa": "PB",
  "localizacao": {
    "latitude": -7.1215000,
    "longitude": -34.8829000,
    "datumGeodesico": "SIRGAS 2000"
  },
  "altitude": 220.50,
  "extensaoConhecida": 1450.2500,
  "dataUltimaInspecao": "2025-01-10",
  "acessoPermitido": true
}
```

## Conceitos para explicar

- **DTO:** contrato de entrada ou saida separado da entidade, que nao permite enviar o identificador gerado nem colecoes de entidades.
- **Bean Validation:** `@Valid` executa as anotacoes do pedido; os limites de texto e precisao acompanham as colunas, e latitude/longitude respeitam seus intervalos.
- **Spring Data JPA:** a interface herda `findById`, `findAll`, `saveAndFlush` e `delete`; o Spring fornece a implementacao.
- **Transacao:** escritas agrupam alteracoes; leituras sao marcadas como `readOnly`. O flush antecipa a verificacao de restricoes antes da resposta.
- **JWT:** apos login, o cliente envia `Authorization: Bearer <token>`. O servidor valida assinatura e claims, e transforma o perfil do token em uma autoridade.
- **Autenticacao e autorizacao:** autenticacao identifica o usuario; autorizacao verifica se seu perfil pode executar a operacao.
- **OpenAPI e Swagger UI:** OpenAPI descreve o contrato; Swagger UI apresenta essa descricao e permite enviar requisicoes.

## Materiais das aulas

- Aula 11: controlador REST, verbos, `ResponseEntity` e tratamento de erros.
- Aula 12: arquitetura em camadas, `JpaRepository` e transacoes.
- Aulas 13 e 14: Spring Security, autorizacao por perfil e JWT.
- Aula 15: anotacoes OpenAPI e uso do Bearer no Swagger.

## Setores de pesquisa

Um setor pertence a uma caverna. O pedido envia `idCaverna`; o servico busca essa caverna antes de salvar. Se ela nao existir, retorna 404. A entidade responsavel pela chave estrangeira e `SetorPesquisa`, pois nela esta o `@ManyToOne` com `@JoinColumn`. Ao trocar a caverna, o servico tambem atualiza as listas de setores das duas cavernas dentro da transacao.

O `SetorPesquisaMapper` usa ModelMapper para copiar os atributos do pedido. O identificador do setor e a associacao com a caverna sao ignorados nesse mapeamento: o identificador e gerado pelo banco, e a caverna e carregada pelo servico. A resposta mostra apenas `idCaverna`, sem expor o grafo das entidades.

| Metodo | Caminho | Resultado | Perfil |
| --- | --- | --- | --- |
| POST | `/api/setores-pesquisa` | 201 e `Location`; 400 ou 404 para dados invalidos ou caverna inexistente | PESQUISADOR ou ADMINISTRADOR |
| GET | `/api/setores-pesquisa?page=0&size=10&sort=denominacao,asc` | 200 e pagina | CONSULTA, PESQUISADOR ou ADMINISTRADOR |
| GET | `/api/setores-pesquisa/{id}` | 200 ou 404 | CONSULTA, PESQUISADOR ou ADMINISTRADOR |
| PUT | `/api/setores-pesquisa/{id}` | 200 ou 404; substitui os dados | PESQUISADOR ou ADMINISTRADOR |
| DELETE | `/api/setores-pesquisa/{id}` | 204, 404 ou 409 | PESQUISADOR ou ADMINISTRADOR |

Para demonstrar, crie uma caverna, use seu identificador no JSON abaixo e crie um setor. Liste, consulte, atualize e remova o setor pelo Swagger. Teste uma caverna inexistente, dados invalidos e a troca para outra caverna existente. Se houver coletas ou expedicoes vinculadas, a exclusao pode resultar em 409. O formato dos erros e responsabilidade do tratamento global.

```json
{
  "denominacao": "Salao Principal",
  "dificuldade": "BAIXO",
  "profundidadeMaxima": 36.20,
  "extensaoAproximada": 410.00,
  "descricao": "Setor utilizado para observacao cientifica.",
  "riscoInundacao": false,
  "situacaoSetor": "SECO",
  "idCaverna": 1
}
```

Os valores aceitos para `dificuldade` sao `BAIXO`, `MODERADO`, `ALTO` e `EXTREMO`; para `situacaoSetor`, sao `SECO`, `MOLHADO`, `ALAGADO`, `INSTAVEL` e `INTERDITADO`. O cliente deve substituir `idCaverna` por um identificador existente.

## Planos, autorizacoes e relatorios

Cada plano de seguranca, autorizacao ambiental ou relatorio final pertence a uma expedicao. A chave estrangeira unica nas entidades limita a associacao a um registro de cada tipo por expedicao. Os pedidos enviam somente `idExpedicao`; o servico verifica se a expedicao existe e vincula os dois lados da associacao. Como a relacao inversa usa `orphanRemoval`, o PUT preserva a expedicao original; uma tentativa de troca retorna 409. O cadastro da expedicao tambem recebe e cria seu plano de seguranca.

| Recurso | Caminho |
| --- | --- |
| Plano de seguranca | `/api/planos-seguranca` |
| Autorizacao ambiental | `/api/autorizacoes-ambientais` |
| Relatorio final | `/api/relatorios-finais` |

Em cada caminho, `POST` cria e devolve 201 com `Location`; `GET` lista com `page`, `size` e `sort`; `GET /{id}` consulta; `PUT /{id}` substitui os dados; e `DELETE /{id}` remove com 204. Leituras exigem CONSULTA, PESQUISADOR ou ADMINISTRADOR; criacao, atualizacao e exclusao exigem PESQUISADOR ou ADMINISTRADOR. Os servicos executam as operacoes dentro de transacoes e os DTOs nao expõem entidades nem conteudo binario.

O endpoint `PUT /{id}/arquivo` recebe `multipart/form-data` com a parte `arquivo`: um PDF de ate 5 MB. O endpoint `GET /{id}/arquivo` devolve o PDF; se ele nao tiver sido enviado, retorna 404. O upload verifica tipo informado, tamanho e assinatura inicial do arquivo. Esses controles nao substituem uma analise completa do conteudo do PDF. O PUT de dados nao apaga nem altera o arquivo ja salvo.

Exemplos de JSON; substitua `idExpedicao` pelo identificador existente.

**Plano de seguranca**

```json
{
  "procedimentosEvacuacao": "Retorno pelo trajeto principal",
  "pontoExternoEncontro": "Base externa",
  "tempoMaximoSemComunicacaoHoras": 2,
  "telefoneEmergencia": "193",
  "necessitaEquipeMedica": false,
  "idExpedicao": 1
}
```

**Autorizacao ambiental**

```json
{
  "numero": "AUT-001",
  "orgaoEmissor": "Instituto Ambiental",
  "dataEmissao": "2025-01-01",
  "dataValidade": "2027-01-01",
  "situacao": "SOLICITADO",
  "observacoes": "Solicitacao em andamento",
  "idExpedicao": 1
}
```

A data de validade nao pode ser anterior a de emissao. As situacoes sao `SOLICITADO`, `INDEFERIDO`, `DEFERIDO`, `PENDENTE_MUDANCA` e `CANCELADO`.

**Relatorio final**

```json
{
  "titulo": "Relatorio da expedicao",
  "resumo": "Resumo da pesquisa",
  "dataSubmissao": "2025-01-01",
  "numeroTotalPaginas": 12,
  "situacao": "RASCUNHO",
  "publicacaoAutorizada": false,
  "idExpedicao": 1
}
```

As situacoes do relatorio sao `RASCUNHO`, `SUBMETIDO`, `EM_ANALISE`, `AJUSTES_SOLICITADOS`, `APROVADO` e `REPROVADO`.

Para a demonstracao, use uma expedicao ja cadastrada, crie cada recurso, envie um PDF, consulte os dados e baixe o arquivo. Depois atualize os dados, confira se o PDF continua disponivel e remova o recurso. Verifique tambem expedicao inexistente, duplicidade de associacao, arquivo invalido, arquivo ausente, requisicao sem token e perfil sem permissao. O tratamento global dos erros fica em `GlobalExceptionHandler`.

## Verificacao com PostgreSQL

Os cinco CRUDs foram exercitados por HTTP com PostgreSQL 16 em um container temporario. Foram verificados autenticacao, 401 sem token, 403 para escrita com perfil CONSULTA, validacao 400, recurso inexistente 404, conflito 409, paginacao, troca de caverna de um setor e envio e download de PDF. Um arquivo invalido retornou 400 e um upload acima do limite retornou 413. A pagina Swagger e a especificacao OpenAPI responderam 200.

A verificacao revelou que erros encaminhados internamente pelo servidor eram bloqueados pela seguranca e retornavam 403. A configuracao agora permite o encaminhamento de erro (`DispatcherType.ERROR`), preservando as regras de acesso das requisicoes normais. O tratamento global padroniza o JSON dos erros.

## Documentacao e revisao

Os cinco controladores da tarefa 1 declaram o esquema `bearerAuth`, os erros 401 e 403 e os identificadores dos recursos. As listagens documentam os parametros de paginacao e ordenacao; os endpoints de arquivo descrevem o envio multipart. A documentacao dos demais recursos deve acompanhar suas implementacoes.

O tratamento global de conflitos, validacao e recursos inexistentes fornece um corpo de erro padronizado; a seguranca tambem possui tratadores para seus filtros. O tamanho maximo de cada PDF e 5 MB e uma solicitacao multipart pode ter ate 6 MB, incluindo os cabecalhos da requisicao.

## Integracao e otimizacao das listagens

Os controladores usam o tratamento global para conflitos; o `ResponseStatusException` tambem e tratado globalmente, preservando os codigos 400, 404, 409 e 413. O tratamento de permissoes usa as excecoes do Spring Security.

As listagens paginadas de planos, autorizacoes e relatorios usam projecoes JPQL que retornam os campos do DTO e verificam no banco se o arquivo existe, sem retornar os bytes do PDF. O download continua buscando o arquivo individualmente.

Um setor vinculado a expedicoes ou coletas nao pode ser transferido para outra caverna: a operacao retorna 409. Sem esses vinculos, a troca continua permitida. A regra evita que expedicoes e coletas referenciem setores de outra caverna; o servico de expedicao tambem valida os setores recebidos.

A integracao foi verificada com PostgreSQL temporario: operacoes dos cinco CRUDs, status 400/401/403/404/409/413, listagens com e sem arquivo e bloqueio da troca de caverna de setor vinculado. As projecoes retornam apenas os campos do DTO e a verificacao de existencia do PDF.

## Usuarios, perfis e tokens

A administracao de usuarios esta em `/api/usuarios` e exige o perfil ADMINISTRADOR. O administrador pode cadastrar e consultar usuarios, alterar o perfil e ativar ou desativar uma conta. O cadastro recebe login, senha e perfil; a senha e armazenada com BCrypt e nao faz parte da resposta. O sistema impede desativar ou mudar o perfil do ultimo administrador ativo.

Apos o login, o JWT leva o perfil e a versao do token. Em cada requisicao autenticada, o `UsuarioTokenValidator` consulta o usuario no banco e verifica se ele continua ativo e se perfil e versao correspondem aos do token. Alterar o perfil ou o status incrementa a versao; assim, tokens anteriores deixam de ser aceitos e o usuario precisa autenticar-se novamente.

Para demonstrar: como administrador, cadastre um usuario CONSULTA, autentique-o e confira que ele pode consultar, mas nao criar. Altere seu perfil ou desative-o usando o token do administrador e tente novamente com o token antigo: a resposta esperada e 401. Um usuario com perfil insuficiente e token valido recebe 403. Os endpoints de usuarios, amostras e equipamentos informam o esquema Bearer na documentacao Swagger.

## Verificacao de usuarios e concorrencia

Em banco PostgreSQL novo, o Hibernate criou `token_version` como `bigint` obrigatorio. O projeto usa banco novo; a inicializacao automatica nao faz migracao de tabelas antigas com usuarios existentes.

As alteracoes de perfil e status bloqueiam os administradores ativos em ordem de identificador dentro da transacao. Isso faz as operacoes concorrentes aguardarem antes de conferir se resta outro administrador. Foram verificadas duas desativacoes simultaneas e uma desativacao concorrente com mudanca de perfil: em cada caso, uma operacao foi aceita e a outra recebeu 409.

Tambem foram verificados tokens invalidos apos mudanca de perfil e desativacao, 401 sem autenticacao e 403 com perfil insuficiente. Os CRUDs de equipamento e amostra foram exercitados com PostgreSQL, incluindo paginacao, duplicidade e manutencao dos dados apos requisicao invalida. O modelo de amostra possui fotografia, mas o envio e o download desse campo nao fazem parte do escopo atual.

Se o tratamento de erros mudar, repetir as verificacoes dos codigos e do corpo das respostas depois da integracao. As regras de persistencia, permissao e concorrencia podem ser verificadas antes.

## Coletas e movimentacoes

O recurso `/api/coletas-cientificas` liga uma coleta a um pesquisador, a um setor e a uma expedicao. O servico valida que o setor pertence a caverna da expedicao e impede excluir uma coleta com amostras associadas. A expedicao de uma coleta ja criada nao pode ser alterada.

O recurso `/api/movimentacoes-equipamento` registra retirada e devolucao vinculadas a um equipamento, uma expedicao e uma pessoa responsavel. A devolucao nao pode anteceder a retirada, e o estado de retorno exige uma data de devolucao efetiva. Ambos os recursos usam DTOs, paginacao e autorizacao por perfil; suas operacoes sao descritas no Swagger.

Os dois CRUDs foram verificados por HTTP com PostgreSQL temporario, incluindo criacao, consulta, paginacao, atualizacao, exclusao e conflitos de integridade. Um usuario CONSULTA conseguiu listar os recursos e recebeu 403 ao tentar cria-los. Na primeira verificacao, os registros de expedicao e pesquisador foram preparados diretamente no banco temporario.

Na verificacao posterior, os CRUDs de expedicao e pesquisador ja estavam implementados e foram consultados com os dados da carga de demonstracao.

## Expedicoes e consulta Criteria

Uma expedicao pertence a uma caverna e recebe um plano de seguranca no cadastro. Os setores informados precisam pertencer a mesma caverna. O servico verifica as datas e impede trocar a caverna quando existem coletas; na exclusao, movimentacoes vinculadas impedem a remocao. O controlador usa DTOs e delega as regras ao servico transacional.

A rota `GET /api/expedicoes/filtro` aceita filtros opcionais de titulo, situacao, identificador da caverna e inicio previsto. O fragmento customizado do repositorio usa `EntityManager`, `CriteriaBuilder` e `CriteriaQuery`: cria um predicado para cada filtro presente e combina os predicados. Outra consulta conta os resultados para montar a pagina. O filtro por caverna utiliza uma associacao singular, por isso nao multiplica as linhas como um join com colecao. A consulta respeita `sort` nos campos permitidos e, sem ordenacao, usa inicio previsto e identificador crescentes. O carregamento dos setores usa lotes, sem aplicar fetch de colecao na consulta paginada.

No PostgreSQL, a consulta de uma pagina com quatro expedicoes produziu uma consulta adicional para os setores, usando `id_expedicao = any (?)` para buscar os vinculos em lote.

O cadastro de participacoes e a alteracao da expedicao bloqueiam a linha da expedicao durante a transacao. Assim, duas inscricoes simultaneas aguardam a conferencia da capacidade: ao disputar uma vaga, uma foi criada e a outra recebeu 409 no teste com PostgreSQL.

Para explicar o SQL, mostre que os filtros aparecem no `WHERE` com parametros, que `JOIN` busca a caverna, que a consulta de contagem calcula o total e que `OFFSET` e limite selecionam a pagina. A versao completa esta no [relatorio](../docs/relatorio.md). Ative `SPRING_JPA_SHOW_SQL=true` para ver as consultas no console.

## JSON de erros

O `GlobalExceptionHandler` trata excecoes dos controladores; o `SecurityResponseHandler` implementa `AuthenticationEntryPoint` e `AccessDeniedHandler` para falhas que ocorrem na cadeia de filtros. Ambos usam `ErrorResponse`. Exemplo de validacao:

```json
{
  "timestamp": "2026-11-30T12:00:00Z",
  "status": 400,
  "message": "Falha na validação dos dados",
  "path": "/api/cavernas",
  "errors": { "nomeOficial": "não deve estar em branco" }
}
```

`timestamp` e o instante UTC, `status` e o codigo HTTP, `message` descreve o erro, `path` identifica a rota e `errors` relaciona campos invalidos; fora de erros de validacao, o objeto pode estar vazio. Credenciais ou token invalidos produzem 401, perfil insuficiente produz 403, recurso ausente produz 404 e conflito de integridade produz 409. O tratamento nao envia stack trace nem mensagens internas do banco ao cliente.

## Roteiro de demonstracao

1. Inicie um PostgreSQL novo e configure a aplicacao conforme o [README](../README.md). A carga de exemplo esta ativa por padrao; para exibir SQL, defina `SPRING_JPA_SHOW_SQL=true` no processo da aplicacao.
2. Importe a [colecao Postman](../docs/demonstracao/caveresearch.postman_collection.json), execute primeiro os logins e depois a pasta **CRUDs minimos**, na ordem. Ela guarda os identificadores criados e remove a expedicao antes da caverna.
3. Mostre tambem os cenarios 401 e 403 da colecao, uma entrada invalida com 400 e uma busca por ID inexistente com 404. Explique os campos do erro e a diferenca entre autenticacao e autorizacao.
4. Execute a busca Criteria sem filtros e com os quatro filtros. Mostre o SQL no console e explique os predicados e a contagem. Abra a Swagger UI, autentique pelo botao Authorize e execute uma consulta.
5. Mostre um upload e download de PDF e explique que permissoes de escrita e leitura sao diferentes. Os endpoints e exemplos adicionais estao nas [requisicoes HTTP](../docs/demonstracao/caveresearch-demo.http).

Para uma demonstracao pelo terminal, `make demo` executa os dois CRUDs com `curl`, e `make permissoes` demonstra 401, 403, validacao e 404. Execute na raiz com a API iniciada; detalhes e requisitos estao no README.

## Conferencia dos requisitos

| Requisito | Evidencia e situacao |
| --- | --- |
| Dois CRUDs principais | Caverna e expedicao: criacao, listagem, busca, atualizacao e exclusao verificadas por HTTP com PostgreSQL. |
| MVC, DTOs, validacao e persistencia | Controladores, servicos, repositorios, DTOs e mapeadores separados; escrita transacional e JPA com PostgreSQL. |
| Criteria API | Fragmento customizado para expedicoes com quatro filtros opcionais, caverna e paginacao; verificadas consultas sem filtro, com quatro filtros e sem resultados. |
| Erros e seguranca | JSON comum, BCrypt, JWT, usuarios persistidos, perfis e `@PreAuthorize`; verificados 400, 401, 403, 404 e 405. |
| Demonstracao reproduzivel | Carga configuravel para banco novo, colecao Postman, comandos Make com curl e instrucoes no README; a apresentacao presencial deve ser executada pela equipe. |
| Swagger, opcional | OpenAPI e interface acessiveis; operacoes e autenticacao Bearer documentadas. |

A verificacao nao substitui a demonstracao em sala nem cobre todas as combinacoes de integridade e concorrencia dos CRUDs da equipe. A colecao deve ser executada em um banco de demonstracao, pois inclui exclusoes.

## Alem do minimo pedido

- Foram implementados CRUDs de outros recursos alem de caverna e expedicao, incluindo os cinco recursos da tarefa 1.
- O envio e o download de PDF abrangem plano, autorizacao e relatorio, com validacao basica e limite de tamanho.
- O gerenciamento de usuarios permite perfis, ativacao e desativacao, revogacao de tokens por versao e protecao do ultimo administrador ativo.
- Ha Swagger com autenticacao Bearer e dados de demonstracao com perfis e associacoes diferentes.
