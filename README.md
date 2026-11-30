# caveresearch

Sistema academico para modelagem e persistencia de informacoes relacionadas a expedicoes cientificas subterraneas.

## Objetivo

O projeto utiliza Spring Boot e mapeamento objeto-relacional com Jakarta Persistence/JPA, Hibernate ORM e PostgreSQL para uma API de expedicoes cientificas.

## Dominio

O sistema representa uma organizacao de pesquisa ambiental responsavel por expedicoes cientificas em cavernas e ambientes subterraneos. O dominio envolve:

- cavernas;
- setores de pesquisa;
- pessoas, pesquisadores e guias de espeleologia;
- expedicoes;
- participantes de expedicoes;
- planos de seguranca;
- autorizacoes ambientais;
- equipamentos;
- movimentacoes de equipamentos;
- coletas cientificas;
- amostras;
- relatorios cientificos.

## Tecnologias

- Java 25
- Maven Wrapper com Apache Maven 3.9.16
- Spring Boot 4.1.2
- Spring Web
- Spring Data JPA
- Spring Security e JWT
- Jakarta Bean Validation
- springdoc-openapi 3.2.0 e Swagger UI
- ModelMapper
- Jakarta Persistence/JPA
- Hibernate ORM
- PostgreSQL
- Narayana JTA
- Lombok
- Docker
- Docker Compose
- Git

Jakarta Persistence/JPA define a especificacao usada para persistencia. Hibernate ORM e o provider JPA. PostgreSQL e o banco de dados local, e Lombok reduz boilerplate nas entidades e embeddables.

## Implementacao atual

O projeto ja contem:

- entidades JPA em `src/main/java/br/edu/ifpb/caveresearch/model/entity`;
- objetos incorporaveis `Endereco` e `Localizacao`;
- enums do dominio em `model/enums`;
- heranca JPA `JOINED` em `Pessoa`, com subclasses `Pesquisador` e `GuiaEspeleologia`;
- relacionamentos JPA `OneToOne`, `OneToMany`, `ManyToOne` e `ManyToMany`;
- campos binarios mapeados com `@Lob` para arquivos, mapas e fotografias;
- configuracao de conexao em `application.properties`;
- `orm.xml` com named queries;
- repositories com consultas JPQL, `JOIN FETCH`, projections e downloads de campos binarios;
- DTO `ExpedicaoResumo` para consulta projetada;
- codigo de carga de dados em `DatabaseSeeder`;
- inicializacao Spring Boot em `Application`;
- documentacao de modelagem e consultas em `docs/`.

A API possui autenticacao JWT, gerenciamento de usuarios e endpoints para os recursos do dominio, incluindo cavernas e expedicoes. O schema local e atualizado pelo Hibernate via `spring.jpa.hibernate.ddl-auto=update`.

Em um banco novo, a carga inicial esta ativada por padrao e cria dados de exemplo e os usuarios `admin.demo`, `pesquisador.demo`, `consulta.demo` e `inativo.demo`, com a senha `CaveResearch@2026`. Use essas credenciais apenas em ambiente de demonstracao. Para desativar a carga, defina `APP_SEED_ENABLED=false` e configure `ADMIN_LOGIN` e `ADMIN_PASSWORD` para criar o primeiro administrador.

A colecao [Postman](docs/demonstracao/caveresearch.postman_collection.json) e as [requisicoes HTTP](docs/demonstracao/caveresearch-demo.http) utilizam os dados de demonstracao. Execute os logins antes das operacoes protegidas. Para visualizar o SQL durante a demonstracao, defina `SPRING_JPA_SHOW_SQL=true` no ambiente da aplicacao.

## Demonstracao pelo terminal

Com PostgreSQL e API iniciados, instale GNU Make, Python 3 e curl e execute na raiz do projeto:

```bash
make ajuda
make login
make cavernas
make expedicoes
make filtros
make permissoes
make demo
```

Os comandos autenticam automaticamente com os usuarios da carga e exibem os resultados HTTP em JSON. `make permissoes` demonstra 401, 403, 400 e 404. `make demo` cria, lista, consulta, atualiza e remove uma caverna e uma expedicao de demonstracao. Se houver interrupcao ou erro durante o fluxo, os registros ja criados podem permanecer no banco; seus identificadores aparecem no terminal.

Para usar outra porta ou credencial, informe, por exemplo, `make cavernas BASE_URL=http://localhost:18080 LOGIN=admin.demo SENHA=CaveResearch@2026`. Para alterar o executavel Python, use `PYTHON=python3` quando necessario. `make permissoes` tambem utiliza o usuario `consulta.demo` da carga inicial.

## Documentacao

- [Modelagem conceitual](docs/modelagem.md)
- [Relatorio de consultas da aplicacao](docs/relatorio.md)
- [Tratamento de buscas N+1](docs/BuscasN+1.md)

## Banco local

Copie `.env.example` para `.env` e ajuste os valores se necessario. O arquivo `.env` nao deve ser versionado.

Variaveis usadas pelo PostgreSQL no Docker:

- `POSTGRES_DB`
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `POSTGRES_PORT`

Para subir o PostgreSQL:

```bash
docker compose up -d
```

Para visualizar os servicos:

```bash
docker compose ps
```

Para acompanhar os logs:

```bash
docker compose logs -f postgres
```

Para encerrar os containers:

```bash
docker compose down
```

Para encerrar os containers e remover tambem o volume persistente:

```bash
docker compose down -v
```

O comando `docker compose down -v` apaga os dados locais armazenados no volume do PostgreSQL.

## Configuracao JPA

A conexao e configurada em `src/main/resources/application.properties`.

Por padrao, a conexao usa:

- host: `localhost`
- porta: `5432`
- banco: `caveresearch`
- usuario: `caveresearch`
- senha: `caveresearch`

As seguintes variaveis de ambiente podem sobrescrever a configuracao padrao:

- `POSTGRES_HOST`
- `POSTGRES_PORT`
- `POSTGRES_DB`
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`

## Execucao

Pre-requisitos:

- JDK 25 ou superior;
- Docker e Docker Compose;
- PostgreSQL iniciado com `docker compose up -d`.

Para compilar no Windows:

```bash
.\mvnw.cmd clean compile
```

Para compilar no Linux/macOS:

```bash
./mvnw clean compile
```

Para executar a aplicacao pela IDE, rode a classe:

```text
br.edu.ifpb.caveresearch.Application
```

Tambem e possivel executar pelo Maven:

```bash
.\mvnw.cmd spring-boot:run
```

No Linux/macOS:

```bash
./mvnw spring-boot:run
```

## Documentacao da API

Com a aplicacao em execucao, acesse:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI: http://localhost:8080/v3/api-docs

## Autenticacao

Configure as variaveis de ambiente da aplicacao antes de inicia-la:

- `JWT_SECRET`: chave secreta com pelo menos 32 bytes;
- `ADMIN_LOGIN`: login do administrador inicial;
- `ADMIN_PASSWORD`: senha inicial com pelo menos 12 caracteres e no maximo 72 bytes.

O projeto considera um banco novo para criacao das tabelas pelo Hibernate. O administrador inicial e criado somente quando nao existem usuarios cadastrados. As senhas sao armazenadas com BCrypt. Defina essas variaveis no ambiente do processo Java; o arquivo `.env` do Docker Compose nao e carregado automaticamente pela aplicacao. A carga de demonstracao cria seus proprios usuarios quando ativada.

Envie `POST /api/autenticacao/login` com `Content-Type: application/json`:

```json
{ "login": "seu-login", "senha": "sua-senha" }
```

A resposta contem `accessToken`, `tokenType` e `expiresIn` (segundos). Envie o token no cabecalho `Authorization: Bearer <token>` ou pelo botao Authorize do Swagger.

As tarefas e o andamento estao em [todo.md](todo.md).

## Usuarios e perfis

Um administrador pode cadastrar e consultar usuarios em `/api/usuarios`, alterar o perfil em `PATCH /api/usuarios/{id}/perfil` e ativar ou desativar contas em `PATCH /api/usuarios/{id}/status`. O login deve ser unico, e a senha deve ter pelo menos 12 caracteres e no maximo 72 bytes.

Ao alterar o perfil ou o status de um usuario, os tokens emitidos anteriormente para ele deixam de ser validos. O ultimo administrador ativo nao pode ser desativado nem ter seu perfil alterado.

