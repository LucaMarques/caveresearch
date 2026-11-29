1 - Luca
2 - 
3 - Mariana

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

- [x] Integrar e verificar com PostgreSQL os cinco CRUDs e o tratamento global de erros.
- [x] Verificar o CRUD de setor de pesquisa e suas associacoes com PostgreSQL.
- [x] Verificar o CRUD e os arquivos de plano de seguranca com PostgreSQL.
- [x] Verificar o CRUD e os arquivos de autorizacao ambiental com PostgreSQL.
- [x] Verificar o CRUD e os arquivos de relatorio final com PostgreSQL.
- [x] Documentar os endpoints da tarefa 1, incluindo autenticacao, erros e multipart no Swagger.
- [x] Documentar autenticacao e requisitos Bearer dos endpoints de usuarios, amostras e equipamentos.
- [ ] Complementar a documentacao dos demais recursos conforme forem implementados.
- [x] Verificar com PostgreSQL as listagens de planos, autorizacoes e relatorios sem carregamento de arquivos binarios.
- [x] Verificar com PostgreSQL o bloqueio de troca da caverna de um setor ja vinculado a expedicoes.
- [x] Verificar equipamento e amostra com PostgreSQL: CRUD, paginacao, conflitos e manutencao dos dados apos falha.
- [x] Verificar 401, 403, revogacao de tokens e protecao do ultimo administrador no gerenciamento de usuarios.
- [ ] Validar integridade, transacoes, paginacao e arquivos dos demais CRUDs conforme forem implementados.

### 2

- [ ] CRUD de expedicao e suas associacoes. Validar que os setores pertencem a caverna da expedicao e alinhar a criacao do plano de seguranca, marcado como obrigatorio no modelo.
- [ ] Definir e testar a exclusao de expedicao: o modelo usa `cascade = ALL` e `orphanRemoval` para plano, autorizacao, relatorio, participacoes e coletas; movimentacoes nao usam cascade.
- [ ] CRUD de participacao em expedicao.
- [ ] CRUD de pesquisador.
- [ ] CRUD de guia de espeleologia.
- [ ] Consulta dinamica de expedicoes com Criteria API, quatro filtros e paginacao.
- [ ] Preparar carga de dados reproduzivel e colecao de requisicoes para demonstracao. O `DatabaseSeeder` anterior ainda nao e executado automaticamente pelo Spring; incluir cenarios de usuarios e perfis distintos, associacoes e arquivos.
- [ ] Explicar no relatorio a seguranca e o SQL da consulta Criteria.

### 3

- [ ] CRUD de coleta cientifica e suas associacoes.
- [x] CRUD de amostra.
- [ ] Implementar e verificar envio e download da fotografia de amostra, se previsto no contrato da API.
- [x] Concluir e verificar o CRUD de equipamento: ja existem endpoints e DTOs, mas faltam paginacao, tratamento de conflitos, documentacao e verificacao integrada.
- [ ] CRUD de movimentacao de equipamento.
- [x] Tratamento global de erros, validacao, respostas 401/403 e testes da seguranca; erros dos recursos da tarefa 1 integrados. Incluir instante, status, mensagem, caminho e erros por campo; tratar 401/403 tambem na cadeia de filtros.
- [ ] Revisar e testar as permissoes em todas as operacoes e aplicar `@PreAuthorize` em todos os endpoints sob sua responsabilidade.
- [x] Criar gerenciamento de usuarios e perfis restrito a administradores, com senhas BCrypt e invalidacao de tokens ao alterar perfil ou status.
- [x] Verificar a criacao de `token_version` em banco novo; o projeto usara um banco novo, sem migracao de dados antigos.
- [x] Verificar a regra do ultimo administrador sob alteracoes simultaneas e testar revogacao de JWT, 401 e 403 com usuarios distintos.

