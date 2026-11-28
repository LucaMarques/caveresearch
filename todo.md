1 - Luca
2 - 
3 - 

# Tarefas

## Feito

- Base Spring Boot, PostgreSQL, JPA e Swagger.
- Modelo de dominio e consultas da etapa anterior preservados.
- Esqueletos de controller, service e Spring Data para as entidades concretas do dominio.
- Login com usuario persistido, BCrypt e emissao e validacao de JWT.
- Criacao inicial opcional de administrador por variaveis de ambiente.
- CRUD de cavernas com DTOs, validacao, paginacao, permissoes e documentacao basica no Swagger; verificado por HTTP com PostgreSQL temporario.
- CRUD de setores de pesquisa com associacao a caverna, validacao, paginacao e permissoes; verificado por HTTP com PostgreSQL temporario.
- CRUDs de plano de seguranca, autorizacao ambiental e relatorio final, com upload e download de PDF; verificados por HTTP com PostgreSQL temporario.

## Permissoes

- Consultas: CONSULTA, PESQUISADOR ou ADMINISTRADOR.
- Criacao, atualizacao, exclusao e upload: PESQUISADOR ou ADMINISTRADOR.
- Usuarios e perfis: ADMINISTRADOR.
- Login e documentacao: publicos.

A configuracao HTTP aplica essas regras gerais. Os endpoints futuros devem declarar `@PreAuthorize` e verificar regras especificas do recurso.

## Pendente

Os comentarios `TODO [1]`, `TODO [2]` e `TODO [3]` identificam os responsaveis. Os demais CRUDs devem ser conferidos individualmente; os cinco recursos da tarefa 1 possuem operacoes HTTP implementadas. Cada responsavel deve aplicar e testar `@PreAuthorize` em todas as operacoes dos seus recursos, incluindo consultas, alteracoes e arquivos.

### 1

- [ ] Integrar o CRUD de caverna ao tratamento global de erros quando estiver disponivel.
- [x] Verificar o CRUD de setor de pesquisa e suas associacoes com PostgreSQL.
- [x] Verificar o CRUD e os arquivos de plano de seguranca com PostgreSQL.
- [x] Verificar o CRUD e os arquivos de autorizacao ambiental com PostgreSQL.
- [x] Verificar o CRUD e os arquivos de relatorio final com PostgreSQL.
- [ ] Documentar operacoes, DTOs, erros e multipart no Swagger.
- [ ] Validar integridade, transacoes, paginacao e arquivos dos CRUDs da equipe.

### 2

- [ ] CRUD de expedicao e suas associacoes.
- [ ] CRUD de participacao em expedicao.
- [ ] CRUD de pesquisador.
- [ ] CRUD de guia de espeleologia.
- [ ] Consulta dinamica de expedicoes com Criteria API, quatro filtros e paginacao.
- [ ] Preparar carga de dados reproduzivel e colecao de requisicoes para demonstracao.
- [ ] Explicar no relatorio a seguranca e o SQL da consulta Criteria.

### 3

- [ ] CRUD de coleta cientifica e suas associacoes.
- [ ] CRUD de amostra.
- [ ] CRUD de equipamento.
- [ ] CRUD de movimentacao de equipamento.
- [ ] Tratamento global de erros, validacao, respostas 401/403 e testes da seguranca; integrar os erros dos recursos da tarefa 1 e substituir seus tratamentos locais de conflito.
- [ ] Revisar e testar as permissoes em todas as operacoes e aplicar `@PreAuthorize` em todos os endpoints sob sua responsabilidade.
- [ ] Criar gerenciamento de usuarios e perfis restrito a administradores.

