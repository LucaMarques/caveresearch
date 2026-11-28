# Estudo para a apresentacao - cavernas e setores

Este documento acompanha os CRUDs de cavernas e setores da tarefa 1. Os outros recursos e o tratamento global de erros continuam no [todo.md](../todo.md).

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

Dados invalidos devem produzir 400. Codigo ambiental duplicado e exclusao que viole chave estrangeira podem produzir 409. As restricoes do banco continuam sendo a garantia final contra duplicidade e referencias invalidas. Atualmente o conflito de integridade tem tratamento local simplificado; o formato global de erros depende da tarefa 3. Sem token valido a resposta esperada e 401; sem perfil suficiente, 403.

## Como demonstrar manualmente

1. Configure banco, `JWT_SECRET`, `ADMIN_LOGIN` e `ADMIN_PASSWORD` como descrito no [README](../README.md). Inicie PostgreSQL e a aplicacao.
2. Abra `http://localhost:8080/swagger-ui/index.html`. Em autenticacao, envie login e senha para obter o `accessToken`. No botao **Authorize**, informe o token.
3. Crie uma caverna com o JSON abaixo. Confira o 201 e o cabecalho `Location`, guardando o identificador retornado.
4. Liste com `page`, `size` e `sort`; busque pelo identificador e substitua os dados com PUT. Envie novamente o objeto completo, alterando os campos desejados.
5. Tente cadastro com codigo repetido e com dados invalidos; consulte um ID inexistente. Por fim, remova uma caverna sem dependencias.
6. Repita uma consulta sem token e uma escrita com perfil CONSULTA para demonstrar 401 e 403. A criacao de usuarios adicionais ainda depende da tarefa 3; ate la, e necessario preparar o usuario de consulta no banco com senha BCrypt.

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

Para demonstrar, crie uma caverna, use seu identificador no JSON abaixo e crie um setor. Liste, consulte, atualize e remova o setor pelo Swagger. Teste uma caverna inexistente, dados invalidos e a troca para outra caverna existente. Se houver coletas ou expedicoes vinculadas, a exclusao pode resultar em 409. O formato global de erros continua pendente na tarefa 3.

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
